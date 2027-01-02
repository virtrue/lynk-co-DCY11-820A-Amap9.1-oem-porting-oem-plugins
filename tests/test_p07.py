import os
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest
from unittest.mock import patch

from tools import p07


class Trial(unittest.TestCase):
    def test_key_roundtrip(self):
        before = {"other": 2, "Pos_Func": "997818", "last": True}
        after = p07.edit_key(before)
        self.assertEqual(after["Pos_Func"], "484886")
        self.assertEqual(list(after), list(before))
        self.assertEqual(p07.edit_key(after, reverse=True), before)
        self.assertEqual(before["Pos_Func"], "997818")

    def test_wrong_key(self):
        for obj in ({}, {"Pos_Func": 997818}, {"Pos_Func": "484886"}):
            with self.assertRaises(ValueError):
                p07.edit_key(obj)

    def test_cli_outside_repo(self):
        with tempfile.TemporaryDirectory() as cwd:
            for args, error in [([], "--trial"), (["--trial", "fix3"], "invalid choice"),
                                (["--trial", "config", "--config", "empty"], "SHA-256")]:
                (Path(cwd) / "empty").touch()
                run = subprocess.run([sys.executable, "-B", p07.__file__, *args],
                                     cwd=cwd, capture_output=True, text=True)
                self.assertEqual(run.returncode, 2)
                self.assertIn(error, run.stderr)

    def test_dependencies(self):
        from lib.p07 import recovery_point, tunnel_point
        self.assertIs(tunnel_point.base, recovery_point)
        self.assertEqual(p07.PLAN["config"]["after"], recovery_point.CONFIG_SHA)
        self.assertEqual(p07.PLAN["fix2"]["before"], recovery_point.ORIGINAL)
        self.assertEqual(p07.PLAN["fix2"]["after"], tunnel_point.FIX2)
        self.assertEqual(p07.PLAN["fix3b"]["before"], tunnel_point.FIX2)
        self.assertEqual(p07.PLAN["fix3b"]["before_size"], p07.PLAN["fix2"]["size"])
        self.assertEqual(p07.PLAN["fix3b"]["size"] - p07.PLAN["fix2"]["size"], 4096)

    def test_bad_inputs(self):
        with self.assertRaisesRegex(ValueError, "config before"):
            p07.replay("config", b"", original_config=b"")
        with self.assertRaisesRegex(ValueError, "config after"):
            p07.replay("fix2", bytes(24256), b"")
        with self.assertRaisesRegex(ValueError, "unknown"):
            p07.replay("fix3", b"")
        with patch.dict(p07.PLAN["config"], size=0, after=p07.sha256(b"").hexdigest()):
            with self.assertRaisesRegex(ValueError, "HSL required"):
                p07.replay("fix3b", b"")
            with self.assertRaisesRegex(ValueError, "fix2 before"):
                p07.replay("fix3b", b"", b"bad")

    @unittest.skipUnless(os.environ.get("P07_MEMBERS"), "optional local members")
    def test_members(self):
        root = Path(os.environ["P07_MEMBERS"])
        original = (root / "69A/libhsl.so").read_bytes()
        config = (root / "fix2/FuncConfig.dat").read_bytes()
        self.assertEqual(config, (root / "fix3b/FuncConfig.dat").read_bytes())
        p07.replay("config", config, original_config=(root / "69A/FuncConfig.dat").read_bytes())
        for target in ("fix2", "fix3b"):
            result = p07.replay(target, config, original)
            self.assertEqual(result, (root / target / "libhsl.so").read_bytes())
            with self.assertRaisesRegex(ValueError, "fix2 before"):
                p07.replay(target, config, result)


if __name__ == "__main__":
    unittest.main()
