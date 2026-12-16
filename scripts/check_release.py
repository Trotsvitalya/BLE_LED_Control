"""Reject mislabeled artifacts before building or publishing a version tag."""
import re
import sys
from pathlib import Path

root = Path(__file__).resolve().parents[1]
tag = sys.argv[1] if len(sys.argv) == 2 else ""
if not re.fullmatch(r"v\d+\.\d+\.\d+", tag):
    raise SystemExit("Expected a semantic version tag such as v1.5.0")
android = (root / "app/build.gradle.kts").read_text(encoding="utf-8")
ios = (root / "ios/project.yml").read_text(encoding="utf-8")
version = re.search(r'versionName\s*=\s*"([^"]+)"', android).group(1)
code = re.search(r"versionCode\s*=\s*(\d+)", android).group(1)
ios_version = re.search(r'MARKETING_VERSION:\s*"([^"]+)"', ios).group(1)
ios_code = re.search(r'CURRENT_PROJECT_VERSION:\s*"([^"]+)"', ios).group(1)
if tag != "v" + version or ios_version != version or ios_code != code:
    raise SystemExit("Tag, Android and iOS version metadata must agree")
if not re.search(r"^## \[" + re.escape(version) + r"\]", (root / "CHANGELOG.md").read_text(encoding="utf-8"), re.M):
    raise SystemExit("The version must have a CHANGELOG.md entry")
print(f"Release metadata agrees: {tag}, build {code}; artifacts still require maintainer signing/review")
