"""Verify P07 trial members in memory. No APK or configuration codec."""
import argparse
from hashlib import sha256
import json
from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[1]
PATCH = ROOT / "patches" / "p07"
PLAN = json.loads((PATCH / "modules.json").read_text("utf8"))
if __name__ == "__main__":
    sys.path.insert(0, str(ROOT))


def edit_key(values, reverse=False):
    """Apply the single plaintext change to a copy, without authorizing a DAT."""
    pairs = json.loads((PATCH / PLAN["config"]["file"]).read_text("utf8"))
    if pairs != {"Pos_Func": ["997818", "484886"]}:
        raise ValueError("unexpected P07 key patch")
    old, new = pairs["Pos_Func"]
    if reverse:
        old, new = new, old
    if values.get("Pos_Func") != old:
        raise ValueError("unexpected Pos_Func value or type")
    return {**values, "Pos_Func": new}


def check(data, stage, field="after"):
    lock = PLAN[stage]
    size = lock.get("before_size", lock["size"]) if field == "before" else lock["size"]
    if len(data) != size or sha256(data).hexdigest() != lock[field]:
        raise ValueError(f"{stage} {field}: member size or SHA-256 mismatch")


def replay(target, config, hsl=None, original_config=None):
    if target not in ("config", "fix2", "fix3b"):
        raise ValueError("unknown P07 target")
    if original_config is not None:
        check(original_config, "config", "before")
    check(config, "config")
    if target == "config":
        if hsl is not None:
            raise ValueError("config does not take HSL")
        return config
    if hsl is None:
        raise ValueError("69A HSL required")
    check(hsl, "fix2", "before")
    from lib.p07 import recovery_point, tunnel_point
    result, _ = recovery_point.build(hsl, config)
    check(result, "fix2")
    if target == "fix3b":
        check(result, "fix3b", "before")
        result, _ = tunnel_point.build(result, config)
        check(result, "fix3b")
    return result


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--trial", required=True, choices=("config", "fix2", "fix3b"))
    parser.add_argument("--config", type=Path, required=True, help="approved FuncConfig.dat")
    parser.add_argument("--original-config", type=Path, help="also verify 69A FuncConfig.dat")
    parser.add_argument("--hsl", type=Path, help="original 69A libhsl.so")
    args = parser.parse_args()
    try:
        result = replay(args.trial, args.config.read_bytes(),
                        args.hsl.read_bytes() if args.hsl else None,
                        args.original_config.read_bytes() if args.original_config else None)
    except (OSError, ValueError) as exc:
        parser.error(str(exc))
    print(PLAN[args.trial]["id"], len(result), sha256(result).hexdigest())


if __name__ == "__main__":
    main()
