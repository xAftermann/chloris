# Chloris
# woldan wno91x xafterman xaeonn
# Copyright 2026. All rights reserved.
"""Starts a dedicated server with Chloris for each target and reads its log.

In: the Gradle builds in build/targets and, for Quilt, the finished jar in dist. Out: one line per target, build/smoke/*.log.
Fabric, NeoForge and Forge run from Gradle. Quilt has no build of its own, so the real jar runs on the real Quilt Loader,
with --api together with Fabric API, which Chloris can live with but does not need.
INVARIANT: eula.txt is never written. Most loaders load their mods and then stop at the missing agreement by themselves.
Forge asks before it loads any mod, so there the game test server runs, which needs no agreement.
NeoForge skips that question in its development runs and opens a real server, so every server only listens on
127.0.0.1 with a free port and is ended as soon as its log says that it is done.
INVARIANT: a target only passes with all three signs: Chloris started, on the right loader, and its entries registered.

    python tools/smoke.py                       every target
    python tools/smoke.py quilt fabric-1.21.11  only targets whose name starts like this
    python tools/smoke.py --api quilt           the same next to Fabric API
    python tools/smoke.py --probe [neoforge-..] also runs tools/probe/Probe.java, NeoForge and Forge
    python tools/smoke.py --wild [neoforge-..]  the same with new chunks in every habitat, takes longer
"""
import json
import os
import re
import shutil
import socket
import subprocess
import sys
import time
import zipfile
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

import buildmod
from checkmod import MANIFEST, cached, get

ROOT = buildmod.ROOT
LOGS = ROOT / "build" / "smoke"
QUILT = "0.30.2"
BAD = re.compile(r"Exception in thread|/(?:ERROR|FATAL)\].*chloris|Failed to start|Mod loading .*(failed|error)|Incompatible mod|ModResolutionException|"
                 r"Missing or unsupported|Couldn't (load|parse)|(error|fail).{0,40}chloris:|chloris:\S+ .{0,40}(error|fail|missing)", re.I)


def maven(repo, name):
    group, artifact, version = name.split(":")[:3]
    path = f"{group.replace('.', '/')}/{artifact}/{version}/{artifact}-{version}.jar"
    return cached("smoke/" + path, repo.rstrip("/") + "/" + path)


def gradle(target):
    kind = buildmod.family(target)
    root = buildmod.WORK / kind
    if kind == "fg6":
        java = buildmod.jdk(17, 17)
        command = [str(java / "bin" / "java"), "-cp", str(root / "gradle" / "wrapper" / "gradle-wrapper.jar"),
                   "org.gradle.wrapper.GradleWrapperMain"]
    else:
        java = buildmod.jdk()
        command = [str(ROOT / "gradlew.bat")] if os.name == "nt" else ["sh", str(ROOT / "gradlew")]
    return [*command, "-p", str(root), "--no-daemon", "--console=plain", f":{target[0]}:{'runGameTestServer' if target[1] == 'forge' else 'runServer'}"], root, java


def quilt(target, urls):
    folder = LOGS / target[0]
    shutil.rmtree(folder, ignore_errors=True)
    (folder / "mods").mkdir(parents=True)
    mc = target[2]
    shutil.copy2(ROOT / "dist" / f"{buildmod.NAME}-{buildmod.version(target)}.jar", folder / "mods")
    if "--api" in sys.argv:
        api = f"{buildmod.FABRICAPI[mc]}+{mc}"
        shutil.copy2(maven("https://maven.fabricmc.net", f"net.fabricmc.fabric-api:fabric-api:{api}"), folder / "mods")
    loader = maven("https://maven.quiltmc.org/repository/release", f"org.quiltmc:quilt-loader:{QUILT}")
    with zipfile.ZipFile(loader) as z:
        needed = json.loads(z.read("quilt_installer.json"))["libraries"]
    paths = [loader, maven("https://maven.fabricmc.net", f"net.fabricmc:intermediary:{mc}")]
    paths += [maven(lib["url"], lib["name"]) for side in ("common", "server") for lib in needed.get(side, [])]
    server = json.loads(get(urls[mc]))["downloads"]["server"]
    jar = cached(f"{mc}/server.jar", server["url"], server["sha1"])
    java = buildmod.jdk(buildmod.java(mc))
    return [str(java / "bin" / "java"), "-Xmx1500M", f"-Dloader.gameJarPath={jar}", "-cp",
            os.pathsep.join(map(str, paths)), "org.quiltmc.loader.impl.launch.knot.KnotServer", "nogui"], folder, java


# The last one is Forge, whose test server finds no tests and gives up
END = re.compile(r"agree to the EULA|Done \(|No test batches|No test functions|required tests? (passed|complete)")


PROBED = re.compile(r"\[probe\] done, (\d+) good, (\d+) bad")


def probe(target, wild):
    """Adds the probe to the sources of the build. The jar in dist is older than that and stays clean."""
    folder = buildmod.WORK / buildmod.family(target) / target[0] / "src" / "main" / "java" / "woldan" / "chloris"
    for name in ("Probe.java", "LifeProbe.java", "FoodProbe.java", "TableProbe.java", "ForgeProbe.java")[:5 if target[1] == "forge" else 4]:
        text = buildmod.process((ROOT / "tools" / "probe" / name).read_text(encoding="utf-8"), target, name)
        (folder / name).write_text(text, encoding="utf-8", newline="\n")
    main_ = (folder / "Chloris.java").read_text(encoding="utf-8")
    if "Probe.start" not in main_:
        main_ = main_.replace("        ChlorisBlocks.finish(platform);\n", "        ChlorisBlocks.finish(platform);\n        Probe.start("
                              f"net.{'minecraftforge' if target[1] == 'forge' else 'neoforged.neoforge'}.server.ServerLifecycleHooks::getCurrentServer, {str(wild).lower()});\n")
    if target[1] == "forge" and buildmod.number(target[2]) >= (1, 21, 5):
        main_ = main_.replace("        ChlorisBlocks.add();\n", "        ChlorisBlocks.add();\n        ForgeProbe.add();\n")
        test = folder.parents[2] / "resources" / "data" / buildmod.ID / "test_instance" / "probe.json"
        test.parent.mkdir(parents=True, exist_ok=True)
        test.write_text(json.dumps({"type": "minecraft:function", "function": "chloris:probe", "structure": "minecraft:igloo/top",
                                    "environment": "minecraft:default", "max_ticks": 100000}), encoding="utf-8")
    (folder / "Chloris.java").write_text(main_, encoding="utf-8", newline="\n")


def properties(folder, wild=False):
    """Settings that keep the server on this computer and the world small."""
    folder.mkdir(parents=True, exist_ok=True)
    with socket.socket() as free:
        free.bind(("127.0.0.1", 0))
        port = free.getsockname()[1]
    (folder / "server.properties").write_text(
        f"server-ip=127.0.0.1\nserver-port={port}\nview-distance=3\nlevel-seed=91\nmax-tick-time=-1\n"
        + ("" if wild else "level-type=minecraft\\:flat\n"), encoding="utf-8")


def end(process):
    """Ends the process with everything it started."""
    if process.poll() is None:
        if os.name == "nt":
            subprocess.run(["taskkill", "/T", "/F", "/PID", str(process.pid)], capture_output=True)
        else:
            os.killpg(process.pid, 9)
        process.wait(30)


def smoke(target, urls, probing=None):
    LOGS.mkdir(parents=True, exist_ok=True)
    log = LOGS / f"{target[0]}.log"
    command, folder, java = quilt(target, urls) if target[1] == "quilt" else gradle(target)
    run = folder if target[1] == "quilt" else buildmod.WORK / buildmod.family(target) / target[0] / "run"
    properties(run, probing == "wild")
    if probing:
        buildmod.prepare(target)
        properties(run, probing == "wild")
        probe(target, probing == "wild")
    stop = PROBED if probing else END
    with open(log, "wb") as out:
        process = subprocess.Popen(command, cwd=folder, env={**os.environ, "JAVA_HOME": str(java)}, stdout=out,
                                   stdin=subprocess.DEVNULL, stderr=subprocess.STDOUT, start_new_session=os.name != "nt")
        try:
            limit = time.monotonic() + 300
            while process.poll() is None and time.monotonic() < limit:
                if stop.search(log.read_text(encoding="utf-8", errors="replace")):
                    break
                time.sleep(0.5)
        finally:
            end(process)
            if probing:
                buildmod.prepare(target)
    text = log.read_text(encoding="utf-8", errors="replace")
    loader = {"fabric": "Fabric", "quilt": "Quilt", "neoforge": "NeoForge", "forge": "Forge"}[target[1]]
    started = re.search(rf"Chloris on {loader}, (\d+) entries", text)
    if not started or "Chloris registered" not in text or not END.search(text):
        return f"{target[0]}: BAŞARISIZ, {log.relative_to(ROOT)}"
    if probing:
        for line in re.findall(r"\[probe\] (?!done).*", text)[:30]:
            print(f"  {target[0]} {line}")
        result = PROBED.search(text)
        if not result or result[2] != "0":
            return f"{target[0]}: BAŞARISIZ, " + (f"{result[2]} hata" if result else "deneme bitmedi")
        return f"{target[0]}: temiz, {result[1]} deneme"
    # Forge 1.21 to 1.21.4 reports its missing tests as a failed start, only this one message is no failure
    # The game says this about the entity of every mod, only its own entities have a data fixer
    text = re.sub(r".*No data fixer registered for chloris:.*", "", text)
    bad = BAD.search(re.sub(r"Failed to start the minecraft server\s+\S*IllegalArgumentException: No test functions were given", "", text))
    return f"{target[0]}: BAŞARISIZ, {bad[0]}" if bad else f"{target[0]}: temiz, {started[1]} kayıt"


def main():
    probing = "wild" if "--wild" in sys.argv else "probe" if "--probe" in sys.argv else None
    chosen = buildmod.choose([arg for arg in sys.argv[1:] if not arg.startswith("--")])
    if probing:
        chosen = [target for target in chosen if target[1] in ("neoforge", "forge")]
    if not chosen:
        sys.exit("Böyle bir hedef yok")
    urls = {v["id"]: v["url"] for v in json.loads(get(MANIFEST))["versions"]}
    # Two at a time, and never two of one family, those share a Gradle build
    queues = {}
    for target in chosen:
        queues.setdefault("quilt" if target[1] == "quilt" else buildmod.family(target), []).append(target)

    def work(queue):
        lines = []
        for target in queue:
            lines.append(smoke(target, urls, probing))
            print(lines[-1], flush=True)
        return lines
    with ThreadPoolExecutor(2) as pool:
        lines = [line for some in pool.map(work, queues.values()) for line in some]
    failed = [line for line in lines if ": temiz" not in line]
    print(f"{len(lines) - len(failed)}/{len(lines)} hedef temiz")
    sys.exit(bool(failed))


if __name__ == "__main__":
    main()
