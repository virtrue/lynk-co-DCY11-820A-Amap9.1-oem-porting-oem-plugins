"""Generate a forward-only Git patch for one approved configuration or UI member."""
import argparse
from pathlib import Path
import subprocess
from tempfile import TemporaryDirectory
from zipfile import ZipFile


def difference(before, after):
    with TemporaryDirectory(prefix="dcy-diff-") as tmp:
        root = Path(tmp)
        (root / "original").write_bytes(before)
        (root / "updated").write_bytes(after)
        proc = subprocess.run(
            ["git", "-c", "core.autocrlf=false", "diff", "--no-index", "--no-textconv",
             "--no-ext-diff", "--no-color", "--binary", "--src-prefix=a/", "--dst-prefix=b/",
             "original", "updated"], cwd=root, stdout=subprocess.PIPE)
        if proc.returncode != 1 or not proc.stdout.startswith(b"diff --git a/original b/updated\n"):
            raise ValueError("Git diff failed or input and output are identical")
        # Both sides must refer to the same local filename when applying outside a checkout.
        patch = proc.stdout.replace(b"diff --git a/original b/updated\n",
                                    b"diff --git a/original b/original\n", 1)
        if b"\nGIT binary patch\n" in patch:
            return patch.split(b"\n\n", 1)[0] + b"\n\n"
        return patch.replace(b"\n+++ b/updated\n", b"\n+++ b/original\n", 1)


if __name__ == "__main__":
    cli = argparse.ArgumentParser(description=__doc__)
    cli.add_argument("official", type=Path)
    cli.add_argument("member")
    cli.add_argument("replacement", type=Path)
    cli.add_argument("out", type=Path)
    args = cli.parse_args()
    with ZipFile(args.official) as stock:
        data = difference(stock.read(args.member), args.replacement.read_bytes())
    with args.out.open("xb") as dest:
        dest.write(data)
