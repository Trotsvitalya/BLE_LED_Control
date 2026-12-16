"""Offline source/resource gates; optionally validate a built, merged manifest."""
import argparse
import json
import re
from pathlib import Path
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
ANDROID = "{http://schemas.android.com/apk/res/android}"


def manifest_check(path):
    root = ET.parse(path).getroot()
    permissions = {node.get(ANDROID + "name") for node in root if node.tag.startswith("uses-permission")}
    forbidden = {"android.permission.INTERNET", "android.permission.ACCESS_NETWORK_STATE"}
    assert not permissions & forbidden, f"Network permission in {path}: {permissions & forbidden}"
    assert root.find("application").get(ANDROID + "allowBackup") == "false", "Automatic backup must stay disabled"
    return permissions


def resource_check():
    base = {node.get("name") for node in ET.parse(ROOT / "app/src/main/res/values/strings.xml").getroot()}
    for path in (ROOT / "app/src/main/res").glob("values*/strings.xml"):
        nodes = list(ET.parse(path).getroot())
        keys = [node.get("name") for node in nodes]
        assert len(keys) == len(set(keys)), f"Duplicate resource: {path}"
        assert set(keys) == base, f"Translation keys differ: {path}: {base ^ set(keys)}"
    ios_base = None
    for path in (ROOT / "ios/BLELEDControl/Resources").glob("*.lproj/Localizable.strings"):
        keys = re.findall(r'^"([^"]+)"\s*=', path.read_text(encoding="utf-8"), re.M)
        assert len(keys) == len(set(keys)), f"Duplicate iOS key: {path}"
        if ios_base is None:
            ios_base = set(keys)
        assert set(keys) == ios_base, f"iOS translations differ: {path}"
    for path in (ROOT / "app/src/main/res").rglob("*.xml"):
        ET.parse(path)
    return len(base)


def catalog_check():
    kt = (ROOT / "app/src/main/java/com/govee/withoutapp/GoveeDeviceCatalog.kt").read_text(encoding="utf-8")
    swift = (ROOT / "ios/BLELEDControl/Models/DeviceCatalog.swift").read_text(encoding="utf-8")
    kotlin_rows = re.findall(r'"([BHR][0-9A-Z]+)" to GoveeModelSpec\(([^\n]+)\)', kt)
    swift_rows = re.findall(r'"([BHR][0-9A-Z]+)": LedModelSpec\(([^\n]+)\)', swift)
    assert len(kotlin_rows) == len(dict(kotlin_rows)), "Duplicate Kotlin catalog model"
    assert len(swift_rows) == len(dict(swift_rows)), "Duplicate Swift catalog model"
    assert len(kotlin_rows) == len(swift_rows) == 5
    def normalize(row):
        return re.sub(r'\b(?:scheme|segments|brightnessMax|brightnessMin|powerMode)\s*[:=]\s*', '', row).replace(' ', '')
    k = {key: normalize(value) for key, value in kotlin_rows}
    s = {key: normalize(value) for key, value in swift_rows}
    assert k == s, f"Platform catalog mismatch: {[key for key in k if k.get(key) != s.get(key)]}"
    return len(k)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--manifest", type=Path, help="Required in CI after assembleDebug: final merged manifest path")
    args = parser.parse_args()
    fixtures = json.loads((ROOT / "docs/protocols/packet-vectors.json").read_text(encoding="utf-8"))["vectors"]
    for vector in fixtures:
        frame = bytes.fromhex(vector["hex"])
        xor = 0
        for byte in frame:
            xor ^= byte
        assert len(frame) == 20 and xor == 0 and vector["source"] and vector["model"]
        assert vector["hardware_verified_here"] is False
    print(f"Verified framing fixtures: {len(fixtures)}")
    source_permissions = manifest_check(ROOT / "app/src/main/AndroidManifest.xml")
    print(f"Source manifest offline: {len(source_permissions)} permissions")
    print(f"Android translations complete: {resource_check()} keys; XML well formed; iOS keys complete")
    print(f"Platform catalog parity: {catalog_check()} entries (no hardware claim)")
    if args.manifest:
        permissions = manifest_check(args.manifest)
        print(f"Merged manifest offline: {args.manifest}; permissions={sorted(permissions)}")


if __name__ == "__main__":
    main()
