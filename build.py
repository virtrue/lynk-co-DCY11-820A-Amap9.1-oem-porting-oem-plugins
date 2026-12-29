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
from zipfile import ZipFile, ZipInfo

ROOT = Path(__file__).resolve().parent
APK_API = "assets/map6/reference/ecarx.adapterapi.jar"
DEX = "classes4.dex"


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
    require(lock["schema"] == 1 and re.fullmatch(r"\d+\.\d+\.\d+", lock["version"]), "version")
    require(lock["versionName"] == f'9.1.0.600087.{lock["version"]}.原厂启动器', "versionName")
    require(set(lock["inputs"]) == {"android-28.jar", "r8.jar", "components.zip", "vehicle.zip"},
            "expected four local dependencies")
    fixed, generated = lock["fixed"], lock["generated"]
    require(not fixed.keys() & generated.keys() and APK_API in fixed, "conflicting component roles")
    require(len(fixed) + len(generated) + lock["official_members"] == lock["members"], "counts")
    for value in [lock["official"], lock["unsigned_sha256"], *lock["inputs"].values(),
                  *fixed.values(), *generated.values()]:
        require(re.fullmatch("[a-f0-9]{64}", value), "invalid hash")
    seen = set()
    mapped = set()
    for item in modules:
        key = item["id"]
        require(key not in seen and set(item["requires"]) <= seen, "invalid dependency order: " + key)
        seen.add(key)
        for path in item["source"]:
            require(name_ok(path) and (ROOT / path).is_file(), "missing source: " + path)
            mapped.add(path)
    require(mapped == {p.relative_to(ROOT).as_posix() for p in (ROOT / "src").glob("*.java")}
            | {"lib/speed_text.py"}, "source inventory")


def check_inputs(lock, official, inputs):
    problems = []
    for path, expected in [(official, lock["official"]),
                           *((inputs / name, h) for name, h in lock["inputs"].items())]:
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


def build_vehicle(lock, inputs, bundle, work):
    android = inputs / "android-28.jar"
    api = work / "api.jar"
    api.write_bytes(bundle.read(APK_API))
    require(digest(api) == lock["fixed"][APK_API], "API mismatch")
    source = work / "source"
    shutil.copytree(ROOT / "src", source / "src")
    with ZipFile(inputs / "vehicle.zip") as private:
        require(len(private.infolist()) == lock["private_java"], "private Java count")
        for item in private.infolist():
            n = item.filename
            require(name_ok(n) and n.startswith(("src/", "stubs/")) and n.endswith(".java"), n)
            path = source / n
            path.parent.mkdir(parents=True, exist_ok=True)
            with path.open("xb") as dest:
                dest.write(private.read(item))
    stubs = javac((source / "stubs").rglob("*.java"), work / "stubs", [android])
    classes = javac((source / "src").rglob("*.java"), work / "classes", [stubs, android, api])
    test_java(work, classes, [api, android])
    out = work / "dex"
    out.mkdir()
    run("java", "-cp", inputs / "r8.jar", "com.android.tools.r8.D8", "--release",
        "--min-api", 24, "--lib", android, "--lib", stubs, "--output", out,
        *sorted(classes.rglob("*.class")))
    dex, = out.glob("*.dex")
    return dex.read_bytes()


def pack(lock, stock, bundle, generated, dest):
    fixed = lock["fixed"]
    require({n: sha(data) for n, data in generated.items()} == lock["generated"],
            "compiled component mismatch; check JDK, source and Python dependencies")
    layout = json.loads(bundle.read("layout.json"))
    names = [row[0] for row in layout]
    require(len(names) == len(set(names)) == lock["members"], "invalid layout")
    require((fixed.keys() | generated.keys()) <= set(names), "unreferenced input")
    require(len(stock.namelist()) == len(set(stock.namelist())), "duplicate official entry")
    copied = 0
    with ZipFile(dest, "x") as result:
        for name, date, method, system, attrs, created, extracted in layout:
            require(name_ok(name) and not name.upper().startswith("META-INF/"), "invalid entry")
            if name in generated:
                data = generated[name]
            elif name in fixed:
                data = bundle.read(name)
                require(sha(data) == fixed[name], "component mismatch: " + name)
            else:
                data = stock.read(name)
                copied += 1
            info = ZipInfo(name, tuple(date))
            info.compress_type, info.create_system, info.external_attr = method, system, attrs
            info.create_version, info.extract_version = created, extracted
            result.writestr(info, data)
    require(copied == lock["official_members"], "official count mismatch")
    with ZipFile(dest) as archive:
        require(archive.namelist() == names and archive.testzip() is None, "output CRC/order")
    actual = digest(dest)
    require(actual == lock["unsigned_sha256"], "unsigned APK mismatch: " + actual)
    print(f"PASS {copied} official + {len(fixed)} local + {len(generated)} generated; SHA-256 {actual}")


def assemble(lock, official, inputs, work, output):
    require(not output.exists(), "output already exists")
    with ZipFile(official) as stock, ZipFile(inputs / "components.zip") as bundle:
        require(sorted(bundle.namelist()) == sorted([*lock["fixed"], "layout.json"]), "local inventory")
        dex = build_vehicle(lock, inputs, bundle, work)
        generated = {DEX: dex, **verify_speed(lock, stock)}
        result = work / "verified.apk"
        pack(lock, stock, bundle, generated, result)
    output.parent.mkdir(parents=True, exist_ok=True)
    with result.open("rb") as src, output.open("xb") as dest:
        shutil.copyfileobj(src, dest)
    require(digest(output) == lock["unsigned_sha256"], "output copy mismatch")


def main():
    cli = argparse.ArgumentParser(description=__doc__)
    commands = cli.add_subparsers(dest="command", required=True)
    commands.add_parser("test", help="run public host tests with Python and JDK only")
    speed = commands.add_parser("verify-speed", help="reproduce the speed display library in memory")
    speed.add_argument("--official", type=Path, required=True)
    for action in ("check", "build"):
        p = commands.add_parser(action)
        p.add_argument("--official", type=Path, required=True)
        p.add_argument("--inputs", type=Path, required=True)
        if action == "build":
            p.add_argument("--out", type=Path, required=True)
    args = cli.parse_args()
    require(__debug__, "run without Python -O")
    lock, modules = read("release.json"), read("modules.json")
    validate(lock, modules)
    print(f'{lock["versionName"]}: {len(modules)} modules')
    if args.command == "verify-speed":
        require(digest(args.official) == lock["official"], "official SHA-256 mismatch")
        with ZipFile(args.official) as stock:
            verify_speed(lock, stock)
        return
    if args.command != "test":
        check_inputs(lock, args.official, args.inputs)
        print("PASS official and local input hashes")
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
    except (OSError, ValueError, ImportError) as error:
        sys.exit(str(error))
