"""Check the Git index, including files staged with git add --force."""
from pathlib import Path
import re
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
FILES = {
    ".gitattributes", ".gitignore", ".github/workflows/test.yml", "README.md",
    "CONTRIBUTING.md", "NOTICE.md", "LICENSE", "build.py", "requirements.txt",
    "release.json", "modules.json", "lib/speed_text.py", "tools/check_public.py",
    "tests/test_build.py", "docs/REPRODUCIBILITY.md",
}
SOURCES = {"BuildFlag", "Dcy91Injector", "AccObserve", "AccPower", "Map5Route", "Map6Volume", "DcySpeed"}
FILES.update(f"src/{s}.java" for s in SOURCES)
PATTERNS = {
    "credential": r"-----BEGIN [A-Z ]*PRIVATE KEY-----|(?:gh[pousr]_|github_pat_)[A-Za-z0-9_]{24,}"
                  r"|(?:password|ksPass|storepass|api[_-]?key|access[_-]?token)\s*[:=]\s*['\"]?\S{5,}",
    "local path": r"(?:\b[A-Z]:[\\/]|/Users[/]|/home[/][^/\s]+/|/sdcard[/]|_work[/]|_workspace管理[/])",
    "driving record": r"\b\d{2,3}\.\d{5,}\s*[,;]\s*\d{2,3}\.\d{5,}|(?:\bboot\d+\b|imei\s*[:=])",
    "embedded data": r"[A-Za-z0-9+/]{180,}={0,2}",
}


def audit(name, mode, data):
    if mode != "100644" or (name not in FILES and not re.fullmatch(
            r"tests/(?:vehicle|storage|bridge|mock)/(?:[\w]+/)*[\w]+\.java", name)):
        return "unexpected file or mode"
    if b"\x00" in data or len(data) > 128 * 1024:
        return "binary or oversized input"
    try:
        text = data.decode("utf-8")
    except UnicodeError:
        return "non-UTF-8 input"
    for reason, pattern in PATTERNS.items():
        if re.search(pattern, text, re.I):
            return reason
    return None


def git(*args):
    return subprocess.check_output(["git", *args], cwd=ROOT)


def main():
    entries = git("ls-files", "--stage", "-z").split(b"\x00")[:-1]
    if not entries:
        sys.exit("empty Git index")
    errors = []
    for entry in entries:
        meta, path = entry.decode("utf8").split("\t", 1)
        mode, oid, stage = meta.split()
        issue = "unmerged input" if stage != "0" else audit(path, mode, git("cat-file", "blob", oid))
        if issue:
            errors.append(f"{path}: {issue}")
    if errors:
        sys.exit("\n".join(errors))
    print(f"PASS {len(entries)} indexed files: paths, modes, text and exposure checks")


if __name__ == "__main__":
    main()
