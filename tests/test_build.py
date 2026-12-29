import copy
import json
from pathlib import Path
import tempfile
import unittest
from zipfile import ZipFile

import build
from tools.check_public import audit


class Guards(unittest.TestCase):
    def setUp(self):
        self.lock = build.read("release.json")
        self.plan = build.read("modules.json")

    def test_release(self):
        build.validate(self.lock, self.plan)
        self.assertEqual(len(self.plan), 62)
        self.assertEqual(self.lock["members"], 1687)

    def test_plan_order(self):
        self.plan[0]["requires"] = [self.plan[-1]["id"]]
        with self.assertRaisesRegex(ValueError, "dependency"):
            build.validate(self.lock, self.plan)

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
            with self.assertRaisesRegex(ValueError, "components.zip"):
                build.check_inputs(self.lock, folder / "missing.apk", folder)

    def test_index_policy(self):
        for name in ("src/test.jar", "tests/mock/a.apk", "private.zip", "logs/demo.txt", "src/Port.java"):
            self.assertIsNotNone(audit(name, "100644", b""))
        for value in [b"\0", b"\xff", b"ghp_" + b"a" * 36, b"x" * 200]:
            self.assertIsNotNone(audit("README.md", "100644", value))
        self.assertIsNotNone(audit("README.md", "120000", b"elsewhere"))
        self.assertIsNone(audit("README.md", "100644", b"example"))

    def test_fake_release(self):
        # Three short synthetic members exercise all origins without proprietary files.
        with tempfile.TemporaryDirectory() as d:
            tmp = Path(d)
            rows = [[n, [1980, 1, 1, 0, 0, 0], 0, 0, 0, 20, 20] for n in ("a", "b", "c")]
            with ZipFile(tmp / "stock", "w") as z:
                z.writestr("a", b"1")
            with ZipFile(tmp / "bundle", "w") as z:
                z.writestr("layout.json", json.dumps(rows))
                z.writestr("b", b"2")
            from zipfile import ZipInfo
            with ZipFile(tmp / "ref", "w") as z:
                for name, data in zip("abc", [b"1", b"2", b"3"]):
                    z.writestr(ZipInfo(name), data)
            lock = dict(fixed={"b": build.sha(b"2")}, generated={"c": build.sha(b"3")},
                        members=3, official_members=1, unsigned_sha256=build.digest(tmp / "ref"))
            with ZipFile(tmp / "stock") as stock, ZipFile(tmp / "bundle") as external:
                build.pack(lock, stock, external, {"c": b"3"}, tmp / "out")
                self.assertEqual((tmp / "out").read_bytes(), (tmp / "ref").read_bytes())
                wrong = copy.deepcopy(lock)
                wrong["fixed"]["b"] = "0" * 64
                with self.assertRaisesRegex(ValueError, "component mismatch"):
                    build.pack(wrong, stock, external, {"c": b"3"}, tmp / "bad")
