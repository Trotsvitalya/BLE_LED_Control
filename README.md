# BLE LED Control

**Your lights. Your control.**

**One app. Multiple brands. Zero cloud.**

English · [Українська](README.uk.md)

An independent local Bluetooth lighting controller. No cloud, accounts, manufacturer API keys, internet permission, tracking, telemetry, analytics or advertisements. Android is the primary application; the iOS companion is experimental.

## Publication scope

This reviewed development snapshot has **five public plaintext Govee profiles**: H6104, H6127, H6159, H617A and H6199. It does not claim support for every unit/firmware. Unknown profiles have no controls. The former 392-row vendor-attributed catalog, encrypted implementation, lookup/effect tables and unqualified multi-vendor builders are excluded pending provenance review. Full local working copies were preserved; Git history was not rewritten. See [publication exclusions](docs/audit/PUBLICATION_REVIEW.md) and [compatibility matrix](docs/SUPPORTED_DEVICES.md).

The secondary slogan states the project mission; other brands require qualified, lawfully sourced implementations before reintroduction. No physical lights were tested in this audit, and simulated packets are not hardware certification.

## Use

1. Install a developer APK you trust or build locally; Android requires API 24 / Android 7.0+. Existing [GitHub releases](https://github.com/Trotsvitalya/BLE_LED_Control/releases) are historical; this session creates no release or tag.
2. Enable Bluetooth and grant Nearby devices access on Android 12+, or legacy location permission on Android 7–11. Older Android may also require location services enabled for scanning.
3. Scan and explicitly select each device you own or may control. Scanning alone sends no control commands. Names and signal strength are not identity proofs; a new/randomized address needs selection again.
4. Use enabled power/brightness/RGB controls. Bulk controls affect only the current authorized selection, optionally narrowed by a saved group.
5. Android H6159 offers **Refresh state**: read-only power, brightness, explicit legacy RGB, raw mode and firmware queries. Requested slider values remain separate from device observations. Query echoes never become confirmed state; an ambiguous initial OFF stays unknown. No inferred Kelvin or continuous disconnected synchronization is displayed.

Encrypted requirements and unknown metadata stop the operation. No pairing secret is requested, extracted or bypassed. A successful GATT write means transport completion, not confirmed physical execution.

## Local features

- RGB/HSV picker, brightness, serialized paced writes, bounded/coalescing queue and retries only before any control frame is submitted.
- Eight existing languages: English, Ukrainian, German, Spanish, French, Polish, Portuguese and Chinese.
- Android: long-press a device name for favorites and requested RGB presets. **Local presets and groups** saves groups and exports/imports validated local configuration. Backups contain local device addresses; importing never grants authorization or sends commands. File-provider I/O runs on a bounded worker.
- Android: long-press the log for explicit redacted JSON diagnostics export. At most 200 events are retained. Names, addresses and unrecognized payload families are omitted. Negotiated MTU is unknown; default MTU is 23. Firmware is shown only when valid readback supplies it.

Scenes, effects, speed, temperature, music/video and interactive segment controls are unavailable in this publication. iOS does not yet have Android’s readback/local configuration/diagnostic export parity. Design SVGs remain illustrations, not authentic hardware screenshots.

## Build and validate

Use JDK **17**, Android SDK **34**, build tools **34.0.0**, and the checked-in Gradle **8.7** wrapper. Set `ANDROID_HOME` or an untracked `local.properties` with `sdk.dir`. Java 25 is incompatible with this toolchain.

```sh
./gradlew test assembleDebug assembleRelease lintDebug lintRelease --no-daemon
python3 scripts/check_project.py --manifest app/build/intermediates/merged_manifests/debug/processDebugManifest/AndroidManifest.xml
python3 scripts/check_publication.py
```

Windows: `gradlew.bat` / `python`. Debug APK: `app/build/outputs/apk/debug/app-debug.apk`. Release APK: `app/build/outputs/apk/release/app-release-unsigned.apk`; it requires maintainer signing and is not an installable signed release. No private signing keys are stored in Git. See [iOS instructions](docs/IOS.md); macOS/Xcode and physical CoreBluetooth checks remain required.

## Audit and contribution

[Final report](docs/audit/FINAL_REPORT.md) · [Project audit](docs/audit/PROJECT_AUDIT.md) · [Upstream comparison](docs/audit/UPSTREAM_COMPARISON.md) · [Lint review](docs/audit/LINT_REVIEW.md) · [Progress](docs/audit/IMPLEMENTATION_PROGRESS.md) · [Hardware procedures](docs/HARDWARE_TESTING.md) · [Architecture](docs/ARCHITECTURE.md).

Read [CONTRIBUTING.md](CONTRIBUTING.md), [SECURITY.md](SECURITY.md), [PROTOCOL_SOURCES.md](docs/PROTOCOL_SOURCES.md), [INTEROPERABILITY.md](docs/INTEROPERABILITY.md), [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) and [ROADMAP.md](ROADMAP.md). The existing [MIT license](LICENSE) is preserved. Public availability, rewriting and AI assistance do not automatically settle third-party rights; this is not a substantiated clean-room implementation. Brands belong to their owners and do not endorse this independent project.
