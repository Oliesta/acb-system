#!/usr/bin/env python3
"""Checks text files for dashes and icons, and Markdown files for broken links.

Run from the repository root: python3 scripts/check_docs.py
"""
import pathlib
import re
import subprocess
import sys

# En dash, em dash, and common emoji ranges, written as codes so this file passes its own check.
BANNED = re.compile("[\u2013\u2014\u2600-\u27bf\U0001f300-\U0001faff]")
LINK = re.compile(r"\]\(([^)\s]+)\)")
HEADING = re.compile(r"^#+ (.+)$", re.M)


def anchor(heading: str) -> str:
    return re.sub(r"[^\w\- ]", "", heading.lower()).strip().replace(" ", "-")


def check(path: pathlib.Path) -> list[str]:
    try:
        text = path.read_text(encoding="utf-8")
    except UnicodeDecodeError:
        return []  # not a text file
    problems = [
        f"{path}:{number}: dash or icon"
        for number, line in enumerate(text.splitlines(), 1)
        if BANNED.search(line)
    ]
    if path.suffix != ".md":
        return problems
    for link in LINK.findall(text):
        if re.match(r"https?:|mailto:", link):
            continue
        file, _, fragment = link.partition("#")
        target = path.parent / file if file else path
        if not target.exists():
            problems.append(f"{path}: broken link {link}")
        elif fragment and fragment not in map(anchor, HEADING.findall(target.read_text(encoding="utf-8"))):
            problems.append(f"{path}: missing heading {link}")
    return problems


def main() -> int:
    # Tracked files, and new ones that are not ignored.
    listed = subprocess.run(
        ["git", "ls-files", "-z", "--cached", "--others", "--exclude-standard"],
        check=True, capture_output=True, text=True,
    ).stdout.split("\0")
    paths = [pathlib.Path(name) for name in listed if name and pathlib.Path(name).is_file()]
    problems = [problem for path in paths for problem in check(path)]
    print("\n".join(problems) or f"{len(paths)} files checked, no problems.")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main())
