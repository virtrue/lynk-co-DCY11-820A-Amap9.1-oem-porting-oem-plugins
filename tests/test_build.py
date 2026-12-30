from pathlib import Path
import re
import subprocess
import tempfile
import unittest
from zipfile import ZipFile, ZipInfo

import build
from tools.check_public import COMPANION, SIGNING, audit
from tools.fetch_tools import fetch
from tools.make_patch import difference
from tools.sync_updates import summaries


class Guards(unittest.TestCase):
    def setUp(self):
        self.lock = build.read("release.json")
        self.plan = build.read("modules.json")

    def test_release(self):
        build.validate(self.lock, self.plan)
        self.assertEqual(len(self.plan), 56)
        self.assertEqual(self.lock["members"], 1692)
        self.assertEqual(len(self.lock["vendor"]), 14)
        self.assertEqual(len(self.lock["patches"]), 11)
        self.assertEqual(len(self.lock["stock_resources"]), 13)
        self.assertEqual(self.lock["stage"], "pre-merge")
        self.assertEqual(self.lock["version"], "0.9.69")

    def test_plan_order(self):
        self.plan[0]["requires"] = [self.plan[-1]["id"]]
        with self.assertRaisesRegex(ValueError, "dependency"):
            build.validate(self.lock, self.plan)

    def test_module_handbook(self):
        folder = build.ROOT / "docs/modules"
        updates = summaries()
        self.assertCountEqual(updates, [m["id"] for m in self.plan])
        for module in self.plan:
            page = (folder / (module["id"] + ".md")).read_text("utf8")
            with self.subTest(module=module["id"]):
                self.assertIn("`" + module["id"] + "`", page.splitlines()[0])
                self.assertEqual(page.count("**最近更新时间**"), 1)
                self.assertIn(updates[module["id"]] + "## 用途\n", page)
                for heading in ("用途", "相关实现", "验收", "回退注意事项"):
                    self.assertIn("## " + heading + "\n", page)
                for dependency in module["requires"]:
                    self.assertIn(f"({dependency}.md)", page)
                for source in module["source"]:
                    if not source.startswith("stubs/"):
                        self.assertIn(f"(../../{source})", page)

    def test_changelog(self):
        changelog = (build.ROOT / "CHANGELOG.md").read_text("utf8")
        self.assertIn("(CHANGELOG.md)", (build.ROOT / "README.md").read_text("utf8"))
        self.assertIn(self.lock["unsigned_sha256"], changelog)
        self.assertIn(f'{self.lock["members"]:,}', changelog)

    def test_document_links(self):
        root = build.ROOT
        for doc in [*root.glob("*.md"), *(root / "docs").rglob("*.md")]:
            for url in re.findall(r"\]\(([^)]+)\)", doc.read_text("utf8")):
                if url.startswith("https://"):
                    continue
                filename, _, fragment = url.partition("#")
                target = (doc.parent / filename).resolve() if filename else doc
                with self.subTest(document=doc.name, link=url):
                    self.assertTrue(target.is_relative_to(root) and target.exists())
                    if fragment:
                        headings = re.findall(r"^#+ (.+)$", target.read_text("utf8"), re.M)
                        anchors = [re.sub(r"[^\w -]", "", h.lower()).replace(" ", "-") for h in headings]
                        self.assertIn(fragment, anchors)

    def test_signing_and_permissions_doc(self):
        text = (build.ROOT / "docs/SIGNING_AND_PERMISSIONS.md").read_text("utf8")
        requested = re.findall(
            r"^.+\| (.+) \|$", text.split("### 沿用的 25 项权限\n")[1].split("## 实际授权")[0], re.M)
        retained = re.findall(r"`((?:android\.permission\.|com\.autonavi\.)[^`]+)`", "\n".join(requested))
        self.assertEqual(len(retained), 25)
        self.assertEqual(len(set(retained)), 25)
        for permission in ("CAR_CONTROL_AUDIO_VOLUME", "CAR_VENDOR_EXTENSION", "CAMERA", "RECORD_AUDIO"):
            self.assertIn(permission, text)
        for filename, link in (("README.md", "docs/SIGNING_AND_PERMISSIONS.md"),
                               ("CHANGELOG.md", "docs/SIGNING_AND_PERMISSIONS.md"),
                               ("docs/modules/README.md", "../SIGNING_AND_PERMISSIONS.md")):
            self.assertIn(link, (build.ROOT / filename).read_text("utf8"))

    def test_rollback_doc(self):
        text = (build.ROOT / "docs/ROLLBACK.md").read_text("utf8")
        for package in ("com.autonavi.amapautp.yh", "ecarx.naviservice", "com.autonavi.amapauto"):
            self.assertIn(package, text)
        for warning in ("车辆停稳并挂 P 挡", "卸载应用会删除该应用的私有数据和设置", "不要在未确认时删除共享地图目录"):
            self.assertIn(warning, text)
        self.assertIn("docs/ROLLBACK.md", (build.ROOT / "README.md").read_text("utf8"))

    def test_public_signing_keys(self):
        self.assertEqual(len(SIGNING), 2)
        for name, expected in SIGNING.items():
            with self.subTest(file=name):
                data = (build.ROOT / name).read_bytes()
                self.assertEqual(build.digest(build.ROOT / name), expected)
                self.assertIsNone(audit(name, "100644", data, approved=SIGNING))
                self.assertIsNotNone(audit(name, "100644", b"changed", approved=SIGNING))

    def test_companion(self):
        plugin = self.lock["companion"]
        self.assertEqual(plugin["file"], COMPANION)
        self.assertEqual(plugin["targetPackage"], self.lock["package"])
        self.assertEqual(plugin["package"], "ecarx.naviservice")
        path = build.ROOT / COMPANION
        self.assertEqual(path.stat().st_size, plugin["bytes"])
        self.assertEqual(build.digest(path), plugin["sha256"])
        approved = {COMPANION: plugin["sha256"]}
        self.assertIsNotNone(audit(COMPANION, "100644", b"changed", approved=approved))
        self.assertIsNotNone(audit("plugins/other.apk", "100644", b"extra", approved=approved))
        for group in ("inputs", "vendor", "patches", "generated"):
            self.assertNotIn(COMPANION, self.lock[group])

    def test_version(self):
        self.lock["version"] += "-test"
        with self.assertRaisesRegex(ValueError, "version"):
            build.validate(self.lock, self.plan)

    def test_bad_names(self):
        for n in ("../a", "src/../x.java", "/tmp/x", "path//to", "x:y", "a\\b", "a/./b"):
            self.assertFalse(build.name_ok(n))

    def test_missing_inputs(self):
        with tempfile.TemporaryDirectory() as tmp:
            folder = Path(tmp)
            with self.assertRaisesRegex(ValueError, "r8.jar"):
                build.check_inputs(self.lock, folder / "missing.apk", folder)

    def test_legacy_module_rejected(self):
        self.plan[-1]["id"] = "render"
        with self.assertRaisesRegex(ValueError, "legacy"):
            build.validate(self.lock, self.plan)

    def test_official_files_protected(self):
        n = next(iter(self.lock["stock_resources"]))
        self.lock["generated"][n] = "0" * 64
        with self.assertRaisesRegex(ValueError, "conflicting"):
            build.validate(self.lock, self.plan)

    def test_stock_gate(self):
        with tempfile.TemporaryDirectory() as tmp:
            z = Path(tmp) / "demo.zip"
            with ZipFile(z, "x") as apk:
                apk.writestr("font", b"original")
            with ZipFile(z) as apk:
                for name in ("font", "missing"):
                    with self.assertRaisesRegex(ValueError, "resource mismatch"):
                        build.check_stock({"stock_resources": {name: build.sha(b"changed")}}, apk)

    def test_premerge_output(self):
        with self.assertRaisesRegex(ValueError, "pre-merge output"):
            build.assemble(self.lock, None, None, None, Path("candidate.apk"))

    def test_existing_tool(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            (root / "r8.jar").write_bytes(b"example")
            fetch(root, "r8.jar", build.sha(b"example"))
            with self.assertRaisesRegex(ValueError, "SHA-256 mismatch"):
                fetch(root, "r8.jar", "0" * 64)
            self.assertEqual((root / "r8.jar").read_bytes(), b"example")

    def test_forward_patch(self):
        with tempfile.TemporaryDirectory() as tmp:
            d = Path(tmp)
            subprocess.run(["git", "init", "--quiet", "--object-format=sha1"], cwd=d, check=True)
            for before, after in [(b"text\n", b"updated\n"), (b"\x00\xff", b"\x00\x01"),
                                  (b"\x00x" * 5000, b"\x00x" * 4999 + b"ab")]:
                patch = difference(before, after)
                self.assertEqual(build.apply_patch(d, before, patch), after)
                with self.assertRaises(ValueError):
                    build.apply_patch(d, before, patch + patch)

    def test_index_policy(self):
        for name in ("src/test.jar", "tests/mock/a.apk", "private.zip", "logs/demo.txt", "src/Port.java"):
            self.assertIsNotNone(audit(name, "100644", b""))
        for value in [b"\0", b"\xff", b"ghp_" + b"a" * 36, b"x" * 200]:
            self.assertIsNotNone(audit("README.md", "100644", value))
        self.assertIsNotNone(audit("README.md", "120000", b"elsewhere"))
        self.assertIsNone(audit("README.md", "100644", b"example"))
        n = "vendor/api/a.jar"
        approved = {n: build.sha(b"\0")}
        self.assertIsNotNone(audit(n, "100644", b"\0"))
        self.assertIsNone(audit(n, "100644", b"\0", approved=approved))
        self.assertIsNotNone(audit(n, "100644", b"\1", approved=approved))

    def test_fake_release(self):
        # Three short synthetic members exercise all origins without proprietary files.
        with tempfile.TemporaryDirectory() as d:
            tmp = Path(d)
            with ZipFile(tmp / "stock", "w") as z:
                z.writestr("a", b"1")
            with ZipFile(tmp / "ref", "w") as z:
                for name, data in zip("abc", [b"1", b"2", b"3"]):
                    item = ZipInfo(name)
                    item.create_system = 0
                    z.writestr(item, data)
            meta = {n: [[1980, 1, 1, 0, 0, 0], 0, 0, 0, 20, 20] for n in "abc"}
            lock = dict(vendor={"b": {"sha256": build.sha(b"2")}}, generated={"c": build.sha(b"3")},
                        metadata=meta, tail=["c"], omit=[], patches={}, stock_resources={"a": build.sha(b"1")},
                        unsigned_bytes=(tmp / "ref").stat().st_size,
                        members=3, official_members=1, unsigned_sha256=build.digest(tmp / "ref"))
            with ZipFile(tmp / "stock") as stock:
                build.pack(lock, stock, {"b": b"2", "c": b"3"}, tmp / "out")
                self.assertEqual((tmp / "out").read_bytes(), (tmp / "ref").read_bytes())
                with self.assertRaisesRegex(ValueError, "component mismatch"):
                    build.pack(lock, stock, {"b": b"0", "c": b"3"}, tmp / "bad")
