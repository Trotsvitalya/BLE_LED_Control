"""Check the actual proposed source tree for excluded research and obvious credentials."""
import argparse
import re
import subprocess
from pathlib import Path

root = Path(__file__).resolve().parents[1]
parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument("--staged", action="store_true", help="Inspect index bytes, rather than working files")
args = parser.parse_args()
command = ["git", "ls-files", "--cached", "-z"]
if not args.staged:
    command.insert(3, "--others")
    command.insert(4, "--exclude-standard")
names = set(filter(None, subprocess.check_output(command, cwd=root).decode().split("\0")))
blocked_suffixes = {".apk", ".xapk", ".apks", ".aab", ".ipa", ".dex", ".class", ".jks", ".keystore", ".p12", ".pfx", ".pem", ".hprof", ".log", ".pyc"}
failures = []
for name in sorted(names):
    path = root / name
    if not args.staged and not path.is_file():
        continue
    if path.suffix.lower() in blocked_suffixes or any(p in {"build", ".gradle", "local-quarantine", "unpacked", "dumps", "__pycache__"} for p in Path(name).parts):
        failures.append(name + ": excluded artifact/private directory")
        continue
    if "GoveeCrypto." in name or path.name.startswith(".env"):
        failures.append(name + ": excluded cipher/credential file")
    data = subprocess.check_output(["git", "show", ":" + name], cwd=root) if args.staged else path.read_bytes()
    if re.search(rb"-----BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY-----|\bgh[pousr]_[A-Za-z0-9]{20,}|\bAKIA[0-9A-Z]{16}\b", data):
        failures.append(name + ": possible credential (value withheld)")
    if path.suffix in {".md", ".kt", ".swift"} and re.search(rb"\bPSK\s*=\s*[\"']", data):
        failures.append(name + ": excluded protocol constant assignment (value withheld)")
    if path.suffix in {".kt", ".swift"} and re.search(rb"javax\.crypto|import CommonCrypto|KELVIN_TINTS|MakingLife|com\.govee\.encryp", data):
        failures.append(name + ": excluded legacy crypto/vendor table signature")
if failures:
    raise SystemExit("\n".join(failures))
print(f"Publication check passed: {len(names)} indexed/candidate paths; no excluded payloads detected")
