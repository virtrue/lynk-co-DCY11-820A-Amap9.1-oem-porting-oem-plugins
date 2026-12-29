"""Offline DCY11 release builder. No download, installation or signing steps."""
import argparse
from hashlib import file_digest, sha256
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
from tempfile import TemporaryDirectory
from zipfile import BadZipFile, ZipFile, ZipInfo

ROOT = Path(__file__).resolve().parent
APK_API = "assets/map6/reference/ecarx.adapterapi.jar"
DEX = "classes4.dex"
LEGACY = {"render", "icons", "fonts", "legacy-frame", "legacy-scale"}
OFFICIAL_NAMES = {
    "libGFrame.so", "libhsl.so", "libcmb_Common.so", "libcmb_MainPackage.so", "libcmb_font_cn.so",
    "nvzhongyin.png", "navigation_widget_close_normal.png", "navigation_widget_close_pressed.png",
    "AmapNumber-Bold.ttf", "Oswald-Regular.ttf", "Roboto-Bold.ttf", "Roboto-Regular.ttf", "icomoon.ttf",
}


def require(ok, reason):
    if not ok:
        raise ValueError(reason)


def read(name):
    return json.loads((ROOT / name).read_text("utf8"))


def digest(path):
    with path.open("rb") as f:
        return file_digest(f, "sha256").hexdigest()


def sha(data):
    return sha256(data).hexdigest()


def name_ok(name):
    return (isinstance(name, str) and "\\" not in name and ":" not in name
            and not any(part in ("", ".", "..") for part in name.split("/")))


def validate(lock, modules):
    require(lock["schema"] == 2 and lock["stage"] == "pre-merge", "not a pre-merge manifest")
    require(re.fullmatch(r"\d+\.\d+\.\d+", lock["version"]), "version")
    require(lock["versionName"] == f'9.1.0.600087.{lock["version"]}.原厂启动器', "versionName")
    require(set(lock["inputs"]) == {"android-28.jar", "r8.jar"}, "compiler inputs")
    stock = lock["stock_resources"]
    require(len(stock) == 13 and {Path(n).name for n in stock} == OFFICIAL_NAMES, "stock inventory")
    seen = set(stock)
    for group in ("vendor", "patches", "generated"):
        require(not seen.intersection(lock[group]), "conflicting component roles")
        seen.update(lock[group])
    require(APK_API in lock["vendor"] and not seen.intersection(lock["omit"]), "component roles")
    require(len(seen) - len(stock) + lock["official_members"] == lock["members"], "counts")
    files = []
    for group in ("vendor", "patches"):
        for name, entry in lock[group].items():
            path = entry["file"]
            require(name_ok(path) and path.startswith(group + "/") and name_ok(name), "component path")
            require(Path(path).name == Path(name).name + (".patch" if group == "patches" else ""),
                    "component filename")
            files.append(path)
    require(len(set(files)) == len(files), "duplicate input")
    for value in [lock["official"], lock["unsigned_sha256"], *lock["inputs"].values(),
                  *stock.values(), *lock["generated"].values(),
                  *(entry["sha256"] for entry in lock["vendor"].values()),
                  *(entry[k] for entry in lock["patches"].values() for k in ("sha256", "output"))]:
        require(re.fullmatch("[a-f0-9]{64}", value), "invalid hash")
    seen = set()
    mapped = set()
    for item in modules:
        key = item["id"]
        require(key not in LEGACY, "legacy resource module: " + key)
        require(key not in seen and set(item["requires"]) <= seen, "invalid dependency order: " + key)
        seen.add(key)
        for path in item["source"]:
            require(name_ok(path) and (ROOT / path).is_file(), "missing source: " + path)
            mapped.add(path)
    require(mapped == {p.relative_to(ROOT).as_posix() for d in ("src", "stubs")
                       for p in (ROOT / d).rglob("*.java")}
            | {"lib/speed_text.py"}, "source inventory")


def check_inputs(lock, official, inputs):
    problems = []
    for path, expected in [(official, lock["official"]),
                           *((inputs / name, h) for name, h in lock["inputs"].items()),
                           *((ROOT / e["file"], e["sha256"]) for group in ("vendor", "patches")
                             for e in lock[group].values())]:
        if not path.is_file():
            problems.append("missing: " + path.name)
        elif digest(path) != expected:
            problems.append("SHA-256 mismatch: " + path.name)
    require(not problems, "\n".join(problems))


def verify_speed(lock, stock):
    from lib import speed_text
    data, _ = speed_text.build(stock.read(speed_text.SO))
    require(sha(data) == lock["generated"][speed_text.SO], "speed library mismatch")
    print("PASS speed library:", sha(data))
    return {speed_text.SO: data}


def run(tool, *args):
    home = os.environ.get("JAVA_HOME")
    binary = Path(home) / "bin" / (tool + (".exe" if os.name == "nt" else "")) if home else tool
    proc = subprocess.run([str(binary), *map(str, args)], capture_output=True, timeout=300)
    log = (proc.stdout + proc.stderr).decode("utf8", "replace")
    require(proc.returncode == 0, f"{tool} failed:\n{log[-2000:]}")
    return log


def classpath(paths):
    return os.pathsep.join(map(str, paths))


def javac(files, dest, libs=()):
    dest.mkdir()
    run("javac", "-proc:none", "-encoding", "UTF-8", "-source", "8", "-target", "8",
        "-classpath", classpath(libs) if libs else dest, "-d", dest, *sorted(files))
    return dest


def java_test(cp, main, count, *args):
    result = run("java", "-cp", classpath(cp), main, *args)
    require(result.count("PASS ") == count, f"{main} expected {count} tests")
    print(f"PASS {main}: {count}")


def test_java(work, production=None, libs=()):
    vehicle = ROOT / "tests/vehicle"
    speed = ROOT / "src/DcySpeed.java"
    if production:
        classes = javac(vehicle.rglob("*.java"), work / "tests", [production, *libs])
        cp = [classes, production, *libs]
    else:
        sources = [speed, ROOT / "src/AccPower.java", ROOT / "src/AccObserve.java",
                   *vehicle.rglob("*.java"), *(ROOT / "tests/mock").rglob("*.java")]
        cp = [javac(sources, work / "tests")]
    java_test(cp, "CheckPower", 29, 2097415, 2097411, 2097415)
    java_test(cp, "CheckAcc", 23)
    java_test(cp, "CheckSpeed", 16)
    # The bridge fixture captures the Java arguments without a running Android process.
    bridge = work / "DcySpeed.java"
    decl = "private static native int publish(int seconds, int millisAndValue);"
    text = speed.read_text("utf8")
    require(text.count(decl) == 1, "unexpected JNI interface")
    bridge.write_text(text.replace(decl, "private static int publish(int s, int v) "
                                         "{ return CheckBridge.capture(s, v); }"), "utf8")
    mock = javac([bridge, ROOT / "tests/bridge/CheckBridge.java"], work / "bridge", cp)
    java_test([mock, *cp], "CheckBridge", 11)
    storage = list((ROOT / "tests/storage").rglob("*.java"))
    if production:
        app = [production, work / "stubs"]
        storage = [p for p in storage if p.name != "StorageInfo.java"]
    else:
        app = []
        storage.append(ROOT / "src/Map5Route.java")
    java_test([javac(storage, work / "storage", app), *app], "CheckMap5", 24)


def build_vehicle(lock, inputs, work):
    android = inputs / "android-28.jar"
    api = ROOT / lock["vendor"][APK_API]["file"]
    stubs = javac((ROOT / "stubs").rglob("*.java"), work / "stubs", [android])
    classes = javac((ROOT / "src").rglob("*.java"), work / "classes", [stubs, android, api])
    test_java(work, classes, [api, android])
    out = work / "dex"
    out.mkdir()
    run("java", "-cp", inputs / "r8.jar", "com.android.tools.r8.D8", "--release",
        "--min-api", 24, "--lib", android, "--lib", stubs, "--output", out,
        *sorted(classes.rglob("*.class")))
    dex, = out.glob("*.dex")
    return dex.read_bytes()


def check_stock(lock, archive):
    names = archive.namelist()
    for n, h in lock["stock_resources"].items():
        require(names.count(n) == 1 and sha(archive.read(n)) == h, "official resource mismatch: " + n)
    print(f'PASS official resources: {len(lock["stock_resources"])}')


def apply_patch(work, before, patch):
    target = work / "original"
    target.write_bytes(before)
    require(patch.startswith(b"diff --git a/original b/original\n")
            and b"\ndiff --git " not in patch, "expected a single-file patch")
    result = subprocess.run(["git", "-c", "core.autocrlf=false", "apply", "--include=original",
                             "--whitespace=nowarn", "-"], input=patch, cwd=work, timeout=60)
    require(result.returncode == 0 and not target.is_symlink(), "git apply failed")
    return target.read_bytes()


def components(lock, stock, work):
    files = {n: (ROOT / e["file"]).read_bytes() for n, e in lock["vendor"].items()}
    folder = work / "apply"
    folder.mkdir()
    subprocess.run(["git", "init", "--quiet", "--object-format=sha1"], cwd=folder, check=True)
    for n, e in lock["patches"].items():
        files[n] = apply_patch(folder, stock.read(n), (ROOT / e["file"]).read_bytes())
        require(sha(files[n]) == e["output"], "patch output mismatch: " + n)
    print(f'PASS {len(lock["patches"])} patches against official APK')
    return files


def pack(lock, stock, files, dest):
    expected = {n: e["sha256"] for n, e in lock["vendor"].items()}
    expected.update({n: e["output"] for n, e in lock["patches"].items()})
    expected.update(lock["generated"])
    require(files.keys() == expected.keys(), "component inventory")
    for n, data in files.items():
        require(sha(data) == expected[n], "component mismatch: " + n)
    require(len(stock.namelist()) == len(set(stock.namelist())), "duplicate official entry")
    names = {n for n in stock.namelist() if not n.upper().startswith("META-INF/")}
    require(set(lock["omit"]) <= names, "unknown omission")
    names = (names - set(lock["omit"])) | files.keys()
    tail = lock["tail"]
    require(set(tail) <= names and lock["metadata"].keys() <= names, "unknown ZIP member")
    names = sorted(names - set(tail)) + tail
    require(len(names) == len(set(names)) == lock["members"], "invalid layout")
    copied = 0
    with ZipFile(dest, "x") as result:
        for name in names:
            require(name_ok(name) and not name.upper().startswith("META-INF/"), "invalid entry")
            if name in files:
                data = files[name]
            else:
                data = stock.read(name)
                copied += 1
            compression = stock.getinfo(name).compress_type if name in stock.NameToInfo else 8
            date, method, system, attrs, created, extracted = lock["metadata"].get(
                name, [(1981, 1, 1, 1, 1, 2), compression, 0, 25165824, 20, 20])
            info = ZipInfo(name, tuple(date))
            info.compress_type, info.create_system, info.external_attr = method, system, attrs
            info.create_version, info.extract_version = created, extracted
            result.writestr(info, data)
    require(copied == lock["official_members"], "official count mismatch")
    with ZipFile(dest) as archive:
        require(archive.namelist() == names and archive.testzip() is None, "output CRC/order")
        check_stock(lock, archive)
    actual = digest(dest)
    require(actual == lock["unsigned_sha256"] and dest.stat().st_size == lock["unsigned_bytes"],
            "unsigned payload mismatch: " + actual)
    print(f"PASS {copied} official + {len(files)} project members; SHA-256 {actual}")


def assemble(lock, official, inputs, work, output):
    if output:
        require(output.name.endswith(".unsigned.zip"), "pre-merge output must end in .unsigned.zip")
        require(not output.exists(), "output already exists")
    with ZipFile(official) as stock:
        check_stock(lock, stock)
        files = components(lock, stock, work)
        files[DEX] = build_vehicle(lock, inputs, work)
        files.update(verify_speed(lock, stock))
        result = work / "verified.zip"
        pack(lock, stock, files, result)
    if output is None:
        return
    output.parent.mkdir(parents=True, exist_ok=True)
    with result.open("rb") as src, output.open("xb") as dest:
        shutil.copyfileobj(src, dest)
    require(digest(output) == lock["unsigned_sha256"], "output copy mismatch")


def main():
    cli = argparse.ArgumentParser(description=__doc__)
    commands = cli.add_subparsers(dest="command", required=True)
    commands.add_parser("test", help="run public host tests with Python and JDK only")
    verify = commands.add_parser("verify-stock", help="check the 13 official members in a local ZIP or APK")
    verify.add_argument("archive", type=Path)
    speed = commands.add_parser("verify-speed", help="reproduce the speed display library in memory")
    speed.add_argument("--official", type=Path, required=True)
    for action in ("check", "build"):
        p = commands.add_parser(action)
        p.add_argument("--official", type=Path, required=True)
        p.add_argument("--inputs", type=Path, required=True)
        if action == "build":
            p.add_argument("--out", type=Path, help="optional pre-merge .unsigned.zip; otherwise verify only")
    args = cli.parse_args()
    require(__debug__, "run without Python -O")
    lock, modules = read("release.json"), read("modules.json")
    validate(lock, modules)
    print(f'PRE-MERGE | base {lock["versionName"]} | {len(modules)} modules')
    if args.command == "verify-stock":
        with ZipFile(args.archive) as archive:
            check_stock(lock, archive)
        return
    if args.command == "verify-speed":
        require(digest(args.official) == lock["official"], "official SHA-256 mismatch")
        with ZipFile(args.official) as stock:
            verify_speed(lock, stock)
        return
    if args.command != "test":
        check_inputs(lock, args.official, args.inputs)
        print("PASS official, compiler, vendor and patch hashes")
        if args.command == "check":
            return
    require(re.search(r"javac 17\b", run("javac", "-version")), "JDK 17 required")
    with TemporaryDirectory(prefix="dcy11-") as tmp:
        if args.command == "test":
            test_java(Path(tmp))
        else:
            assemble(lock, args.official, args.inputs, Path(tmp), args.out)


if __name__ == "__main__":
    try:
        main()
    except (OSError, ValueError, ImportError, BadZipFile, subprocess.SubprocessError) as error:
        sys.exit(str(error))
