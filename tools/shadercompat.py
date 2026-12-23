# Chloris
# woldan wno91x xafterman xaeonn
# Copyright 2026. All rights reserved.
"""Brings the plants of Chloris into the block.properties of Neptune Shader.

In: compat/neptune_shader/chloris_block.properties and the folder of the shader. Out: the names at the end of the lines
with the same number, in that file with --write, otherwise only a count.
INVARIANT: a second run changes nothing. Old names of Chloris are taken out first, lines without them stay as they are.
INVARIANT: a number the shader does not have is an error, the plant would silently become a plain solid.

    python tools/shadercompat.py ../..          only looks
    python tools/shadercompat.py ../.. --write  changes shaders/block.properties
"""
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
LIST = ROOT / "compat" / "neptune_shader" / "chloris_block.properties"
ENTRY = re.compile(r"^block\.(\d+)=((?:.*\\\n)*.*)$", re.M)


def merge(shader, plants):
    """The text of the shader with the names of plants, both in the format of block.properties."""
    mine = {number: names.replace("\\\n", " ").split() for number, names in ENTRY.findall(plants)}
    missing = set(mine) - {number for number, _ in ENTRY.findall(shader)}
    if missing:
        raise ValueError(f"The shader has no block.{', block.'.join(sorted(missing))}")

    def line(match):
        text = re.sub(r"(?: \\\n +chloris:[^\\\n]*?(?= \\|$))+", "", match[0])
        if match[1] in mine:
            names = mine[match[1]]
            text += "".join(" \\\n    " + " ".join(names[i:i + 4]) for i in range(0, len(names), 4))
        return text
    return ENTRY.sub(line, shader)


def main():
    folder = [arg for arg in sys.argv[1:] if not arg.startswith("--")]
    if len(folder) != 1:
        sys.exit(__doc__)
    path = Path(folder[0]) / "shaders" / "block.properties"
    old = path.read_text(encoding="utf-8")
    new = merge(old, LIST.read_text(encoding="utf-8"))
    if merge(new, LIST.read_text(encoding="utf-8")) != new:
        raise ValueError("A second run would change the file again")
    count = new.count("chloris:")
    if "--write" in sys.argv and new != old:
        path.write_text(new, encoding="utf-8", newline="\n")
    print(f"{count} kayıt, " + ("değişiklik yok" if new == old else "yazıldı" if "--write" in sys.argv else "yazılmadı, --write ile yazılır"))


if __name__ == "__main__":
    main()
