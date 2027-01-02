"""Audit the Git index, including forced additions and the exact vendor payload."""
from hashlib import sha256
import json
from pathlib import Path
import re
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
COMPANION = "plugins/naviservice-v4.1.apk"
SIGNING = {
    "docs/signing/aosp-platform.x509.pem": "9837de028f460c35cc8d3fa45f14eecce30f6fbfe4b93d399aef1acb80c20d14",
    "docs/signing/aosp-platform.pk8": "1ad8ef556870edb70f69a9d3c112544c07de5162ba440d84d33f8bb0c5962875",
}
FILES = {
    ".gitattributes", ".gitignore", ".github/workflows/test.yml", "README.md", "CHANGELOG.md",
    "CONTRIBUTING.md", "NOTICE.md", "LICENSE", "build.py", "requirements.txt",
    "release.json", "modules.json", "lib/speed_text.py", "tools/check_public.py",
    "tests/test_build.py", "docs/REPRODUCIBILITY.md", "tools/fetch_tools.py", "tools/make_patch.py",
    "tools/sync_updates.py",
    "docs/SIGNING_AND_PERMISSIONS.md", "docs/signing/README.md", "docs/ROLLBACK.md",
    "docs/P07.md", "docs/P07-usage.md", "tools/p07.py", "tests/test_p07.py",
    "lib/p07/__init__.py", "lib/p07/recovery_point.py", "lib/p07/tunnel_point.py",
    "patches/p07/fc-dcy11-pos-func.keys.json", "patches/p07/modules.json",
}
PATTERNS = {
    "credential": r"-----BEGIN [A-Z ]*PRIVATE KEY-----|(?:gh[pousr]_|github_pat_)[A-Za-z0-9_]{24,}"
                  r"|(?:password|ksPass|storepass|api[_-]?key|access[_-]?token)\s*[:=]\s*['\"]?\S{5,}",
    "local path": r"(?:\b[A-Z]:[\\/]|/Users[/]|/home[/][^/\s]+/|/sdcard[/]|_work[/]|_workspace管理[/])",
    "driving record": r"\b\d{2,3}\.\d{5,}\s*[,;]\s*\d{2,3}\.\d{5,}|(?:\bboot\d+\b|imei\s*[:=])",
    "embedded data": r"[A-Za-z0-9+/]{180,}={0,2}",
}


def audit(name, mode, data, sources=(), approved=None):
    if mode != "100644":
        return "unexpected file mode"
    if approved and name in approved:
        if sha256(data).hexdigest() != approved[name]:
            return "unapproved content"
        if name.startswith("vendor/") or name == COMPANION or name in SIGNING:
            return None
        if not data.startswith(b"diff --git a/original b/original\n"):
            return "unrecognized patch"
        if name == "patches/ProjConfig.json.patch":
            # The context line names the application's ordinary runtime log directory.
            data = data.replace(b'"/sdcard' b'/amapauto9/Log/"', b'""')
    elif name not in FILES and name not in sources and not re.fullmatch(
            r"tests/(?:vehicle|storage|bridge|mock)/(?:[\w]+/)*[\w]+\.java", name):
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
    lock = json.loads(git("show", ":release.json"))
    plan = json.loads(git("show", ":modules.json"))
    sources = {p for item in plan for p in item["source"]
               if re.fullmatch(r"(src|stubs)/(?:\w+/)*\w+\.java", p)}
    handbook = {f'docs/modules/{m["id"]}.md' for m in plan if re.fullmatch(r"[a-z0-9-]+", m["id"])}
    if len(handbook) != len(plan):
        sys.exit("invalid or duplicate module ID")
    handbook.add("docs/modules/README.md")
    approved = {}
    for group, prefix, count in (("vendor", r"vendor/(?:api|panel|host)/[\w.-]+\.(?:dex|arsc|xml|so|jar)", 14),
                                 ("patches", r"patches/[\w.-]+\.patch", 11)):
        items = lock[group].values()
        if len(items) != count or any(not re.fullmatch(prefix, e["file"]) for e in items):
            sys.exit("unexpected " + group + " inventory")
        approved.update({e["file"]: e["sha256"] for e in items})
    if len(approved) != 25 or len(sources) != 60:
        sys.exit("invalid source or component count")
    companion = lock["companion"]
    if companion["file"] != COMPANION or companion["targetPackage"] != lock["package"]:
        sys.exit("unexpected companion APK or map package")
    approved[COMPANION] = companion["sha256"]
    approved.update(SIGNING)
    reviewed = sources | handbook
    required = reviewed | set(approved) | {"README.md", "CHANGELOG.md", "LICENSE", "NOTICE.md",
                                           "build.py", "lib/speed_text.py", "tools/sync_updates.py",
                                           "docs/SIGNING_AND_PERMISSIONS.md"}
    errors = []
    for entry in entries:
        meta, path = entry.decode("utf8").split("\t", 1)
        mode, oid, stage = meta.split()
        required.discard(path)
        issue = "unmerged input" if stage != "0" else audit(
            path, mode, git("cat-file", "blob", oid), reviewed, approved)
        if issue:
            errors.append(f"{path}: {issue}")
    errors.extend("missing: " + path for path in sorted(required))
    if errors:
        sys.exit("\n".join(errors))
    print(f"PASS {len(entries)} indexed files: paths, modes, sources, vendor, companion and patch hashes")


if __name__ == "__main__":
    main()
