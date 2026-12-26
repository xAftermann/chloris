# Chloris
# woldan wno91x xafterman xaeonn
# Copyright 2026. All rights reserved.
"""Builds the mod for every Minecraft version and loader and puts the jars into dist.

Grown out of the buildmod.py of NeptuneAudio and NeptuneWater, but not the same file: those mods are client only and
have one source folder, this one has common, fabric, quilt, neoforge and forge.
In: version.properties, common/src/main and <loader>/src/main. Out: build/targets/<family>, dist/*.jar.

A line like `//? if >=1.21.2` starts a block that only counts for those versions, `//? elif`, `//? else` and `//? end`
go on from there. Lines that do not count stay in the file behind `//~ `, so the source is always ready for MAIN.
A condition is a version comparison or a loader (fabric, forge, neoforge, each also with !), joined with && and ||.

INVARIANT: a quilt target is never compiled. Its jar is the fabric jar of the same name with the other metadata file.
INVARIANT: families are built one after another with one worker pool, parallel decompilers eat all the memory.

    python tools/buildmod.py                 every target
    python tools/buildmod.py fabric-1.21.11  only the targets whose name starts like this
    python tools/buildmod.py --check         only checks that the source is written for MAIN
    python tools/buildmod.py --groups        prints the targets in small groups as JSON, for GitHub Actions
"""
import json
import os
import re
import shutil
import subprocess
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DIST = ROOT / "dist"
WORK = ROOT / "build" / "targets"
LOADER = "0.20.1"
LOOM = "1.20.2"
FORGEGRADLE = "7.0.42"
MODDEV = "2.0.151"
FG6 = "6.0.54"
MIXINGRADLE = "0.7.38"
# ForgeGradle 6 still runs only on Gradle 8 and a JDK Gradle 8 knows
GRADLE8 = "8.14.3"


def properties(path):
    """The key=value lines of a properties file."""
    lines = (line.strip() for line in path.read_text(encoding="utf-8").splitlines())
    return dict(line.split("=", 1) for line in lines if line and not line.startswith("#"))


CENTRAL = properties(ROOT / "version.properties")
VERSION = CENTRAL["version"]
NAME = CENTRAL["name"]
ID = CENTRAL["id"]
# name, loader, version built against, oldest and newest version the jar is for
TARGETS = [(key[7:], key[7:].split("-")[0], *value.split(",")) for key, value in CENTRAL.items() if key.startswith("target.")]
# Resource and data pack format of each version built against, from the version.json of the game.
# Since 1.21.9 a mod declares the data format alone, a range from resource to data is refused by the data side.
PACKFORMAT = {"1.20.1": (15, 15), "1.20.4": (22, 26), "1.21.1": (34, 48), "1.21.4": (46, 61), "1.21.5": (55, 71),
              "1.21.8": (64, 81), "1.21.10": (69, 88), "1.21.11": (75, [94, 1])}
# Only for tools/smoke.py --api, no jar is built against it or asks for it
FABRICAPI = {"1.20.1": "0.92.13", "1.20.4": "0.97.3", "1.21.1": "0.116.19", "1.21.4": "0.119.4", "1.21.5": "0.128.2",
             "1.21.8": "0.136.1", "1.21.10": "0.138.4", "1.21.11": "0.141.7"}
# The Forge and NeoForge build each version is compiled against
FORGE = {"1.20.1": "47.4.32", "1.20.4": "49.2.13", "1.21.1": "52.1.22", "1.21.4": "54.1.22", "1.21.5": "55.1.18",
         "1.21.8": "58.1.26", "1.21.10": "60.1.18", "1.21.11": "61.2.6"}
NEOFORGE = {"1.20.4": "20.4.253", "1.21.1": "21.1.268", "1.21.4": "21.4.161", "1.21.5": "21.5.101",
            "1.21.8": "21.8.57", "1.21.10": "21.10.64", "1.21.11": "21.11.48"}
MAIN = "fabric-1.21.11"
HEADER = "// Chloris\n// woldan wno91x xafterman xaeonn\n// Copyright 2026. All rights reserved.\n\n"
DESCRIPTION = CENTRAL["description"]


def number(text):
    parts = [int(p) for p in text.split(".")]
    return tuple(parts + [0] * (3 - len(parts)))


def java(mc):
    v = number(mc)
    return 17 if v < (1, 20, 5) else 21


def holds(condition, target):
    name, loader, mc = target[0], target[1], number(target[2])
    def atom(a):
        a = a.strip()
        if a.startswith("!"):
            return not atom(a[1:])
        if a in ("fabric", "forge", "neoforge"):
            return loader == a
        found = re.fullmatch(r"(>=|<=|==|!=|>|<)\s*([\d.]+)", a)
        if not found:
            raise ValueError(f"Anlaşılmayan koşul: {a}")
        other = number(found[2])
        return {">=": mc >= other, "<=": mc <= other, "==": mc == other, "!=": mc != other, ">": mc > other, "<": mc < other}[found[1]]
    return any(all(atom(a) for a in part.split("&&")) for part in condition.split("||"))


DIRECTIVE = re.compile(r"^\s*//\? (if|elif|else|end|only)\b ?(.*)$")
HIDDEN = re.compile(r"^(\s*)//~ ?(.*)$")


def process(text, target, where):
    """Returns the text with the lines of other targets hidden, or None when the file is not for this target."""
    out = []
    stack = []  # per open block: [is this branch on, was any branch on, is the block outside on]
    for number_, line in enumerate(text.split("\n"), 1):
        found = DIRECTIVE.match(line)
        if found:
            kind, condition = found[1], found[2].strip()
            if kind == "only":
                if not holds(condition, target):
                    return None
            elif kind == "if":
                outside = all(s[0] for s in stack)
                on = holds(condition, target)
                stack.append([on, on, outside])
            elif kind in ("elif", "else"):
                if not stack:
                    raise ValueError(f"{where}:{number_}: {kind} without if")
                on = not stack[-1][1] and (kind == "else" or holds(condition, target))
                stack[-1][0] = on
                stack[-1][1] |= on
            else:
                if not stack:
                    raise ValueError(f"{where}:{number_}: end without if")
                stack.pop()
            out.append(line)
            continue
        on = all(s[0] for s in stack)
        hidden = HIDDEN.match(line)
        if on and hidden:
            line = hidden[1] + hidden[2]
        elif not on and not hidden and line.strip():
            indent = len(line) - len(line.lstrip())
            line = line[:indent] + "//~ " + line[indent:]
        out.append(line)
    if stack:
        raise ValueError(f"{where}: if without end")
    return "\n".join(out)


def roots(target):
    """The source folders of a target, the shared one first."""
    return [ROOT / folder / "src" / "main" for folder in ("common", target[1])]


def sources(target):
    """Every source file of the target: file, path below java, text."""
    for root in roots(target):
        for path in sorted((root / "java").rglob("*.java")):
            text = process(path.read_text(encoding="utf-8"), target, path.relative_to(ROOT))
            if text is not None:
                yield path, path.relative_to(root), text


def find(name):
    return next(t for t in TARGETS if t[0] == name)


def twin(target):
    """The target whose jar this one is made from."""
    return find("fabric-" + target[0].split("-", 1)[1]) if target[1] == "quilt" else target


def check():
    """common has to be written for MAIN, a loader folder for the newest target of that loader."""
    wrong = []
    for loader in ("fabric", "neoforge", "forge"):
        newest = max((t for t in TARGETS if t[1] == loader), key=lambda t: number(t[2]))
        main_ = find(MAIN)
        for path, rel, text in sources(newest):
            shared = path.is_relative_to(ROOT / "common")
            if shared:
                text = process(path.read_text(encoding="utf-8"), main_, path)
            if text is not None and text != path.read_text(encoding="utf-8"):
                wrong.append(str(path.relative_to(ROOT)))
    for target in TARGETS:
        twin(target)
        list(sources(twin(target)))
    if wrong:
        sys.exit("Kaynak ana hedefe göre yazılmamış: " + ", ".join(sorted(set(wrong))))
    print(f"Kaynak düzgün, {len(TARGETS)} hedef")


def family(target):
    """Targets of one family share one Gradle build, the build plugins of different families do not mix."""
    loader, mc = target[1], number(target[2])
    if loader == "forge":
        return "legacyforge" if mc < (1, 20, 2) else "fg6" if mc < (1, 20, 6) else "forge"
    return loader


def version(target):
    name, loader, mc, low, high = target
    return f"{VERSION}+{loader}-{low}" + ("" if low == high else f"-{high}")


def mixins(target, files):
    """The mixin config, None while there are no mixins. Classes in mixin/client only load in the client."""
    names = {"mixins": [], "client": []}
    for path, rel, text in files:
        place = rel.as_posix().split("/mixin/")
        if len(place) == 2 and "@Mixin" in text:
            names["client" if place[1].startswith("client/") else "mixins"].append(place[1][:-5].replace("/", "."))
    if not any(names.values()):
        return None
    config = {"required": True, "minVersion": "0.8.5", "package": f"woldan.{ID}.mixin",
              "compatibilityLevel": f"JAVA_{java(target[2])}", **names, "injectors": {"defaultRequire": 1}}
    if family(target) in ("legacyforge", "fg6"):
        config["refmap"] = f"{ID}.refmap.json"
    return json.dumps(config, indent=2) + "\n"


def fill(target, text, mixed):
    """Puts the values of the target into a metadata file."""
    name, loader, mc, low, high = target
    values = {"id": ID, "name": NAME, "version": version(target), "description": DESCRIPTION, "low": low, "high": high,
              "java": java(mc), "repository": CENTRAL["repository"], "mixins": f'\n[[mixins]]\nconfig = "{ID}.mixins.json"\n' if mixed else ""}
    return re.sub(r"\$\{(\w+)}", lambda m: str(values[m[1]]), text)


def metadata(target, mixed):
    """Name inside of the jar and text of the file that tells the loader about the mod."""
    loader = target[1]
    source = {"fabric": "fabric.mod.json", "quilt": "quilt.mod.json", "neoforge": "META-INF/neoforge.mods.toml",
              "forge": "META-INF/mods.toml"}[loader]
    text = fill(target, (ROOT / loader / "src" / "main" / "resources" / source).read_text(encoding="utf-8"), mixed)
    if source.endswith(".json"):
        data = json.loads(text)
        if mixed:
            data["mixins" if loader == "fabric" else "mixin"] = [f"{ID}.mixins.json"]
        text = json.dumps(data, indent=2) + "\n"
    elif loader == "neoforge" and number(target[2]) < (1, 20, 5):
        source = "META-INF/mods.toml"
    return source, text


def packmeta(target):
    resource, data = PACKFORMAT[target[2]]
    pack = {"description": f"{NAME}, woldan wno91x xafterman xaeonn"}
    if number(target[2]) >= (1, 21, 9):
        pack.update(min_format=data, max_format=data)
    else:
        pack["pack_format"] = resource
    return json.dumps({"pack": pack}, indent=2) + "\n"


def gradle(target, folder, mixed):
    name, loader, mc, low, high = target
    kind = family(target)
    head = f"""version = "{version(target)}"
group = 'woldan.{ID}'
base {{
    archivesName = '{NAME}'
}}
"""
    tail = f"""
tasks.withType(JavaCompile).configureEach {{
    it.options.encoding = 'UTF-8'
    it.options.release = {java(mc)}
    it.options.compilerArgs << '-Xlint:-options'
}}
"""
    manifest = f"""
jar {{
    manifest {{
        attributes 'MixinConfigs': '{ID}.mixins.json'
    }}
}}
""" if mixed else ""
    refmap = f"""mixin {{
    add sourceSets.main, '{ID}.refmap.json'
    config '{ID}.mixins.json'
}}
""" if mixed else ""
    processor = "    annotationProcessor 'org.spongepowered:mixin:0.8.5:processor'\n" if mixed else ""
    joined = """// Forge looks for the mod class in the folder that holds mods.toml, so both go into one
sourceSets.main {
    def folder = layout.buildDirectory.dir('main')
    output.resourcesDir = folder
    java.destinationDirectory = folder
}

"""
    if kind == "fg6":
        # ForgeGradle 6 compiles Minecraft itself with JavaCompile tasks too, so only ours is touched
        tail = f"""
tasks.named('compileJava') {{
    it.options.encoding = 'UTF-8'
    it.options.release = {java(mc)}
}}
"""
    if kind == "forge":
        # The manifest of the jar names the mixins, but a development run has no jar
        hooks = f"            args '--mixin.config', '{ID}.mixins.json'\n" if mixed else ""
        body = f"""plugins {{
    id 'java'
    id 'net.minecraftforge.gradle'
}}

{head}
{joined}minecraft {{
    runs {{
        // Loads the mods without asking for the EULA first, the usual server of Forge asks before
        register('gameTestServer') {{
            workingDir = layout.projectDirectory.dir('run')
{hooks}        }}
    }}
}}

repositories {{
    minecraft.mavenizer(it)
    maven fg.forgeMaven
    maven fg.minecraftLibsMaven
    mavenCentral()
}}

dependencies {{
    implementation minecraft.dependency('net.minecraftforge:forge:{mc}-{FORGE[mc]}')
}}
{manifest}"""
    elif kind == "fg6":
        body = f"""plugins {{
    id 'net.minecraftforge.gradle'
    id 'org.spongepowered.mixin'
}}

{head}
{joined}minecraft {{
    mappings channel: 'official', version: '{mc}'
    runs {{
        gameTestServer {{
            workingDirectory project.file('run')
            mods {{
                {ID} {{
                    source sourceSets.main
                }}
            }}
        }}
    }}
}}

repositories {{
    mavenCentral()
}}

dependencies {{
    minecraft 'net.minecraftforge:forge:{mc}-{FORGE[mc]}'
{processor}}}

{refmap}
jar.finalizedBy('reobfJar')
{manifest}"""
    elif kind == "legacyforge":
        body = f"""plugins {{
    id 'net.neoforged.moddev.legacyforge'
}}

{head}
legacyForge {{
    version = '{mc}-{FORGE[mc]}'
    runs {{
        gameTestServer {{
            type = 'gameTestServer'
        }}
    }}
    mods {{
        {ID} {{
            sourceSet sourceSets.main
        }}
    }}
}}

{refmap}
dependencies {{
{processor}}}
{manifest}"""
    elif kind == "neoforge":
        body = f"""plugins {{
    id 'net.neoforged.moddev'
}}

{head}
neoForge {{
    version = '{NEOFORGE[mc]}'
    runs {{
        server {{
            server()
            programArgument '--nogui'
        }}
    }}
    mods {{
        {ID} {{
            sourceSet sourceSets.main
        }}
    }}
}}
"""
    else:
        body = f"""plugins {{
    id 'net.fabricmc.fabric-loom-remap'
}}

{head}
dependencies {{
    minecraft "com.mojang:minecraft:{mc}"
    mappings loom.officialMojangMappings()
    modImplementation "net.fabricmc:fabric-loader:{LOADER}"
}}
"""
    (folder / "build.gradle").write_text(HEADER + body + tail, encoding="utf-8")


# Folders in data were renamed in 1.21
FOLDERS = (("/tags/block/", "/tags/blocks/"), ("/tags/item/", "/tags/items/"), ("/tags/entity_type/", "/tags/entity_types/"),
           ("/loot_table/", "/loot_tables/"), ("/recipe/", "/recipes/"), ("/advancement/", "/advancements/"))


def older(data, mc):
    """Turns JSON written for the newest version into what the version mc reads."""
    if isinstance(data, list):
        return [older(value, mc) for value in data]
    if not isinstance(data, dict):
        return data
    data = {key: older(value, mc) for key, value in data.items()}

    def ingredient(value):
        return {"tag": value[1:]} if value.startswith("#") else {"item": value}
    if str(data.get("type", "")).startswith("minecraft:crafting_"):
        if mc < (1, 21, 2):
            if "ingredients" in data:
                data["ingredients"] = [ingredient(value) for value in data["ingredients"]]
            if "key" in data:
                data["key"] = {key: ingredient(value) for key, value in data["key"].items()}
        if mc < (1, 20, 5):
            data["result"] = {"item" if key == "id" else key: value for key, value in data["result"].items()}
    if data.get("type") in ("minecraft:smelting", "minecraft:smoking", "minecraft:campfire_cooking"):
        if mc < (1, 21, 2):
            data["ingredient"] = ingredient(data["ingredient"])
        if mc < (1, 20, 5):
            data["result"] = data["result"]["id"]
    if "display" in data and "criteria" in data:
        # An advancement. Pictures were named by their whole path before 1.21.5, icons were no item stacks before 1.20.5
        display = data["display"]
        if "background" in display and mc < (1, 21, 5):
            space, path = display["background"].split(":")
            display["background"] = f"{space}:textures/{path}.png"
        if mc < (1, 20, 5):
            display["icon"] = {"item": display["icon"]["id"]}
    if data.get("condition") == "minecraft:match_tool" and "predicates" in data["predicate"] and mc < (1, 20, 5):
        data["predicate"] = {"enchantments": [{"enchantment": entry["enchantments"], "levels": entry["levels"]}
                                              for entry in data["predicate"]["predicates"]["minecraft:enchantments"]]}
    return data


def convert(target, resources):
    """Rewrites the data of common for the version of the target and drops what belongs to another loader."""
    mc = number(target[2])
    for loader in ("neoforge", "forge"):
        if loader != target[1]:
            for folder in (resources / "data" / ID / loader, resources / "data" / loader):
                if folder.is_dir():
                    shutil.rmtree(folder)
    if mc >= (1, 21, 5):
        return
    for path in sorted((resources / "data").rglob("*.json")):
        name = "/" + path.relative_to(resources).as_posix()
        if mc < (1, 21):
            for new, old in FOLDERS:
                if name.startswith(f"/data/{ID}{new}") or name.startswith(f"/data/minecraft{new}") or name.startswith(f"/data/c{new}"):
                    name = name.replace(new, old, 1)
        text = json.dumps(older(json.loads(path.read_text(encoding="utf-8")), mc), indent=2, ensure_ascii=False) + "\n"
        out = resources / name[1:]
        if out != path:
            path.unlink()
            out.parent.mkdir(parents=True, exist_ok=True)
        out.write_text(text, encoding="utf-8", newline="\n")


def prepare(target):
    folder = WORK / family(target) / target[0]
    if folder.exists():
        shutil.rmtree(folder)
    files = list(sources(target))
    for path, rel, text in files:
        out = folder / "src" / "main" / rel
        out.parent.mkdir(parents=True, exist_ok=True)
        out.write_text(text, encoding="utf-8", newline="\n")
    resources = folder / "src" / "main" / "resources"
    shutil.copytree(ROOT / "common" / "src" / "main" / "resources", resources, dirs_exist_ok=True)
    convert(target, resources)
    config = mixins(target, files)
    if config:
        (resources / f"{ID}.mixins.json").write_text(config, encoding="utf-8")
    # Read by the update checker
    (resources / f"{ID}.properties").write_text(f"version={version(target)}\n", encoding="utf-8")
    place, text = metadata(target, bool(config))
    (resources / place).parent.mkdir(parents=True, exist_ok=True)
    (resources / place).write_text(text, encoding="utf-8")
    if target[1] != "fabric":
        # Fabric and Quilt make up a pack.mcmeta that fits resources and data, a real one would fit only one of them
        shutil.copy2(resources / "assets" / ID / "icon.png", resources / f"{ID}.png")
        (resources / "pack.mcmeta").write_text(packmeta(target), encoding="utf-8")
    gradle(target, folder, bool(config))


def quilt(target):
    """Makes the Quilt jar from the Fabric jar, True when it worked."""
    source = DIST / f"{NAME}-{version(twin(target))}.jar"
    if not source.is_file():
        return False
    with zipfile.ZipFile(source) as old, zipfile.ZipFile(DIST / f"{NAME}-{version(target)}.jar", "w", zipfile.ZIP_DEFLATED) as new:
        mixed = f"{ID}.mixins.json" in old.namelist()
        for info in old.infolist():
            if info.filename == f"{ID}.properties":
                new.writestr(info.filename, f"version={version(target)}\n")
            elif info.filename != "fabric.mod.json":
                new.writestr(info, old.read(info))
        new.writestr(*metadata(target, mixed))
    return True


def githubjdks():
    """The JDKs of a GitHub runner, their places are in JAVA_HOME_17_X64 and the like."""
    return [Path(home) for key, home in sorted(os.environ.items()) if re.fullmatch(r"JAVA_HOME_\d+_\w+", key)]


def jdk(low=25, high=99):
    homes = [Path(os.environ["JAVA_HOME"])] if os.environ.get("JAVA_HOME") else []
    homes += githubjdks()
    for base in (os.environ.get("ProgramFiles"), "/usr/lib/jvm"):
        if base:
            homes += sorted(Path(base).glob("Eclipse Adoptium/*")) + sorted(Path(base).glob("Java/*")) + sorted(Path(base).glob("*"))
    if os.environ.get("APPDATA"):
        homes += list(Path(os.environ["APPDATA"]).glob(".minecraft/runtime/java-runtime-epsilon/*/java-runtime-epsilon"))
    for home in homes:
        exe = home / "bin" / ("javac.exe" if os.name == "nt" else "javac")
        if exe.is_file():
            found = re.search(r"javac (\d+)", subprocess.run([str(exe), "-version"], capture_output=True, text=True).stdout)
            if found and low <= int(found[1]) <= high:
                return home
    sys.exit("JDK 25 veya yenisi bulunamadı")


PLUGIN_REPOS = {
    "fabric": "https://maven.fabricmc.net/",
    "forge": "https://maven.minecraftforge.net/",
    "legacyforge": "https://maven.neoforged.net/releases",
    "fg6": "https://maven.minecraftforge.net/",
    "neoforge": "https://maven.neoforged.net/releases",
}
PLUGIN_IDS = {
    "fabric": [("net.fabricmc.fabric-loom-remap", LOOM)],
    "forge": [("net.minecraftforge.gradle", FORGEGRADLE)],
    "legacyforge": [("net.neoforged.moddev.legacyforge", MODDEV)],
    "fg6": [("net.minecraftforge.gradle", FG6), ("org.spongepowered.mixin", MIXINGRADLE)],
    "neoforge": [("net.neoforged.moddev", MODDEV)],
}


def run(kind, group, daemon):
    """Builds one family in its own Gradle build, True when something failed."""
    root = WORK / kind
    root.mkdir(parents=True, exist_ok=True)
    for target in group:
        prepare(target)
    ids = "\n".join(f"        id '{i}' version '{v}'" for i, v in PLUGIN_IDS[kind])
    (root / "settings.gradle").write_text(HEADER + f"""pluginManagement {{
    repositories {{
        maven {{ url = uri('{PLUGIN_REPOS[kind]}') }}
        maven {{ url = uri('https://repo.spongepowered.org/repository/maven-public/') }}
        mavenCentral()
        gradlePluginPortal()
    }}
    plugins {{
{ids}
    }}
}}

rootProject.name = '{NAME}{kind.capitalize()}'
include {", ".join(repr(t[0]) for t in group)}
""", encoding="utf-8")
    runtimes = [str(p).replace("\\", "/") for p in Path(os.environ.get("APPDATA", "~")).glob(
        ".minecraft/runtime/*/*/*") if (p / "bin").is_dir() and p.name == p.parent.parent.name]
    runtimes += [str(p).replace("\\", "/") for p in (Path.home() / ".gradle" / "neptune-runtimes").glob("*") if (p / "bin").is_dir()]
    runtimes += [str(p).replace("\\", "/") for p in githubjdks()]
    (root / "gradle.properties").write_text("org.gradle.jvmargs=-Xmx2G\norg.gradle.parallel=false\norg.gradle.workers.max=2\n"
                                            f"org.gradle.java.installations.paths={','.join(runtimes).encode('ascii', 'backslashreplace').decode().replace(chr(92) + 'x', chr(92) + 'u00')}\n", encoding="utf-8")
    home = jdk()
    wrapper = [str(ROOT / "gradlew.bat")] if os.name == "nt" else ["sh", str(ROOT / "gradlew")]
    if kind == "fg6":
        # Its own wrapper on Gradle 8, run by JDK 17
        (root / "gradle" / "wrapper").mkdir(parents=True, exist_ok=True)
        shutil.copy2(ROOT / "gradle" / "wrapper" / "gradle-wrapper.jar", root / "gradle" / "wrapper")
        (root / "gradle" / "wrapper" / "gradle-wrapper.properties").write_text(
            "distributionBase=GRADLE_USER_HOME\ndistributionPath=wrapper/dists\nzipStoreBase=GRADLE_USER_HOME\n"
            f"zipStorePath=wrapper/dists\ndistributionUrl=https\\://services.gradle.org/distributions/gradle-{GRADLE8}-bin.zip\n",
            encoding="utf-8")
        home = jdk(17, 17)
        java = home / "bin" / ("java.exe" if os.name == "nt" else "java")
        wrapper = [str(java), "-cp", str(root / "gradle" / "wrapper" / "gradle-wrapper.jar"), "org.gradle.wrapper.GradleWrapperMain"]
    done = subprocess.run([*wrapper, "-p", str(root), "--daemon" if daemon else "--no-daemon", "--continue",
                           *[f":{t[0]}:build" for t in group]], cwd=root, env={**os.environ, "JAVA_HOME": str(home)})
    return done.returncode != 0


def groups(size=6):
    """Targets of one family together, so a runner needs only the tools of one loader."""
    out = []
    for kind in dict.fromkeys(family(t) for t in TARGETS if t[1] != "quilt"):
        names = [t[0] for t in TARGETS if family(t) == kind]
        # The Quilt jars come from the same runner as the Fabric jars they are made from
        out += [{"name": f"{kind}-{i // size + 1}", "targets": " ".join(names[i:i + size] + ([n.replace("fabric", "quilt") for n in names[i:i + size]] if kind == "fabric" else []))} for i in range(0, len(names), size)]
    return out


def choose(args):
    """The targets with these names, a text that is no whole name stands for every name that starts with it."""
    names = {t[0] for t in TARGETS}
    return [t for t in TARGETS if not args or any(t[0] == a or (a not in names and t[0].startswith(a)) for a in args)]


def main():
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    # A wrong word must never start a build, it would write over the jars in dist
    if {a for a in sys.argv[1:] if a.startswith("--")} - {"--groups", "--check", "--daemon"}:
        sys.exit("buildmod.py [hedef ...] [--check | --groups] [--daemon]")
    if "--groups" in sys.argv:
        print(json.dumps(groups()))
        return
    check()
    if "--check" in sys.argv:
        return
    chosen = choose(args)
    if not chosen:
        sys.exit("Böyle bir hedef yok")
    compiled = [t for t in TARGETS if t in {twin(c) for c in chosen}]
    failed = False
    for kind in dict.fromkeys(family(t) for t in compiled):
        failed |= run(kind, [t for t in compiled if family(t) == kind], "--daemon" in sys.argv)
    DIST.mkdir(exist_ok=True)
    for target in {*compiled, *chosen}:
        (DIST / f"{NAME}-{version(target)}.jar").unlink(missing_ok=True)
    made = []
    for target in compiled:
        libs = WORK / family(target) / target[0] / "build" / "libs"
        jar = libs / f"{NAME}-{version(target)}.jar"
        if jar.is_file():
            shutil.copy2(jar, DIST)
            made.append(target[0])
    made += [t[0] for t in chosen if t[1] == "quilt" and quilt(t)]
    missing = [t[0] for t in chosen if t[0] not in made]
    print(f"Hazır: {len(made)} jar", "" if not missing else f"| Olmadı: {', '.join(missing)}")
    if failed or missing:
        sys.exit(1)


if __name__ == "__main__":
    main()
