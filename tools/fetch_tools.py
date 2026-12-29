"""Fetch just the two compiler JARs from Google Maven and Maven Central."""
import argparse
from concurrent.futures import ThreadPoolExecutor
from hashlib import file_digest
import json
from pathlib import Path
import shutil
from tempfile import TemporaryDirectory
from urllib.request import urlopen

ROOT = Path(__file__).resolve().parents[1]
URLS = {
    "android-28.jar": "https://repo.maven.apache.org/maven2/org/robolectric/android-all/"
                      "9-robolectric-4913185-2/android-all-9-robolectric-4913185-2.jar",
    "r8.jar": "https://dl.google.com/dl/android/maven2/com/android/tools/r8/9.5.28/r8-9.5.28.jar",
}


def verify(path, expected):
    with path.open("rb") as stream:
        if file_digest(stream, "sha256").hexdigest() != expected:
            raise ValueError("SHA-256 mismatch: " + path.name)


def fetch(folder, name, expected):
    destination = folder / name
    if not destination.exists():
        with TemporaryDirectory(dir=folder) as tmp:
            part = Path(tmp) / name
            with urlopen(URLS[name], timeout=90) as src, part.open("xb") as out:
                shutil.copyfileobj(src, out)
            verify(part, expected)
            with part.open("rb") as src, destination.open("xb") as out:
                shutil.copyfileobj(src, out)
    verify(destination, expected)
    print("PASS", name, expected)


def main():
    cli = argparse.ArgumentParser(description=__doc__)
    cli.add_argument("--inputs", type=Path, required=True)
    args = cli.parse_args()
    args.inputs.mkdir(parents=True, exist_ok=True)
    lock = json.loads((ROOT / "release.json").read_text("utf8"))["inputs"]
    with ThreadPoolExecutor(max_workers=2) as pool:
        jobs = [pool.submit(fetch, args.inputs, n, lock[n]) for n in URLS]
        for job in jobs:
            job.result()


if __name__ == "__main__":
    main()
