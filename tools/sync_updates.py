"""Copy the update date and feature from the handbook index to each module page."""
from datetime import date
import json
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
FOLDER = ROOT / "docs/modules"
ROW = re.compile(
    r"^\| \[[^]\n]+\]\(([a-z0-9-]+)\.md\) \| `\1` \| "
    r"((?:≤ )?(\d{4}-\d{2}-\d{2})(?:（合入）)?) \| ([^|\n]+) \|$", re.M
)
BLOCK = re.compile(r"^> \*\*最近更新时间\*\*：.*\n>\n> \*\*最后更新功能\*\*：.*\n\n", re.M)


def summaries():
    rows = ROW.findall((FOLDER / "README.md").read_text("utf8"))
    plan = json.loads((ROOT / "modules.json").read_text("utf8"))
    if sorted(row[0] for row in rows) != sorted(m["id"] for m in plan):
        raise ValueError("expected one dated handbook row per module ID")
    result = {}
    for key, label, day, feature in rows:
        date.fromisoformat(day)
        if not feature.strip():
            raise ValueError(f"missing feature: {key}")
        result[key] = (f"> **最近更新时间**：{label} · [日期说明](README.md#更新日期说明)\n>\n"
                       f"> **最后更新功能**：{feature}\n\n")
    return result


def main():
    changes = {}
    for key, block in summaries().items():
        path = FOLDER / f"{key}.md"
        original = path.read_text("utf8")
        text = BLOCK.sub("", original)
        if text.count("\n## 用途\n") != 1 or "**最近更新时间**" in text:
            raise ValueError(f"unexpected module page layout: {key}")
        updated = text.replace("\n## 用途\n", f"\n{block}## 用途\n")
        if updated != original:
            changes[path] = updated
    for path, text in changes.items():
        path.write_text(text, encoding="utf8", newline="\n")
    print(f"Updated {len(changes)} module pages")


if __name__ == "__main__":
    main()
