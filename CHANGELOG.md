# Changelog


## Unreleased — reviewed development snapshot

- Publish only five public plaintext Govee profiles. Preserve and exclude the inherited crypto/embedded constant, bulk catalog, tint/effect tables and unqualified vendor/advanced builders pending provenance review; do not rewrite history.
- Preserve user SKU-boundary fixes, explicit device authorization, safe bulk/group scope, lifecycle cancellation, bounded queues and non-replay retries.
- Fix query echoes being misreported as OFF/brightness/mode. Add H6159 read-only legacy RGB/raw-mode/firmware refresh without invented Kelvin or universal EE20 decoding.
- Add the write gate used by Android and deterministic fake callback tests; expand malformed, boundary, queue, retry, state and configuration tests.
- Reject duplicate backup keys and malformed UTF-8. Keep local favorites, groups, presets, bounded worker I/O and redacted diagnostic export.
- Replace full RecyclerView invalidations with asynchronous item diffs; localize readouts, remove inactive resources/overdraw and add themed launcher icon support.
- Revalidate debug/release builds, tests, lint, both offline manifests, signing status, source publication exclusions and Git synchronization. Exact final counts are in docs/audit/FINAL_REPORT.md.

Historical release notes below describe prior source and unverified claims; they are not current compatibility or hardware certification. No stable release or tag is created by this review.

## [1.5.0] - 2026-12-16
### Added
- **In-App Language Picker (Android & iOS 15+):** Switch dynamically between System Default and 8 languages (`English`, `Українська`, `Deutsch`, `Español`, `Français`, `Polski`, `Português`, `中文`) directly from the header bar.
- **Expanded Govee Catalog to 392 SKUs & Encrypted `0xE7` Sessions:** Full `AES-ECB + RC4` (historical protocol constant omitted) 2-step session handshake (`GoveeCrypto`), `2b12` BGC capability read, `1.15 s` reconnect cooldown, and support for all 8 Govee schemes (`legacy_02`, `h6006`, `h6188`, `h60a6`, `h61a8`, `h6061`, `h3010` 3-frame `0xA3`, `kelvin_v9`) plus special power modes.
- **Native iOS 15+ Companion App (`ios/`):** SwiftUI + CoreBluetooth implementation with full protocol parity, compiled 13-size `AppIcon` asset catalog, and unsigned `.ipa` CI builds.
- **Automated BLE Protocol Unit Tests & Gradle Wrapper:** Added `LedProtocolVerificationTest` verifying cryptographic test vectors, all 392 Govee SKUs, and all 8 BLE ecosystems on every CI run via `./gradlew testDebugUnitTest`.
- **Automated GitHub Releases & Documentation Suite:** Added tag-driven `.github/workflows/release.yml`, brand assets (`docs/assets/`), UI visuals (`docs/screenshots/`), modular protocol specs (`docs/protocols/`), `SUPPORTED_DEVICES.md`, `ARCHITECTURE.md`, `IOS.md`, `ROADMAP.md`, `SECURITY.md`, and `CODE_OF_CONDUCT.md`.

### Fixed
- **MohuanLED:** Corrected solid RGB frame to 7-byte `69 96 05 02 R G B`, added `BJ_LED_M` (`0x06` power-on), and mapped all 22 dynamic effects (`0x00..0x15`).
- **LotusLamp X & MELK:** Aligned power ON/OFF and speed (`len=0x07`) packets with official `E1Achieve` frames and added `ELK-BLEDWCT` dual-white CCT (`0x7E 07 05 02`).
- **BanlanX (`SP6xxE`):** Implemented variant-accurate `0xA0` (`SP611E`), `0xAA` (`SP601E`), `0x88` (`SP602E`/`SP608E`), and `0x53` (`SP630E`) frames and scenes.
- **MiPow Playbulb & SP110E:** Routed 8-byte Playbulb effects to `0xfffb` (`PLAYBULB_EFFECT_UUID`) while keeping 4-byte WRGB writes on `0xfffc`, and added SP110E Auto-Cycle (`0x06`) with clamped `1..120` presets.

## [1.4.0] - 2026-12-09
### Added
- **Multi-language support (8 languages, auto-selected by OS locale):** English, Ukrainian, Spanish, German, French, Polish, Portuguese, Simplified Chinese.
- **Additional BLE LED protocols:** Initial BanlanX, MiPow Playbulb, `SP105E`/`SP107E`/`SP108E`, `KS03~`, `BLEDOM`, `duoCo`, `Zengge`, `SurpLife`, `MagicHue`, and `iDeal LED` discovery prefixes.
- **Effect Speed slider** and **TV Camera Ambilight controls** (`MELK-TVLed` / `SXY-TVled`).

### Fixed
- Corrected `LOTUS_SCENES` names and hex IDs (`0x87..0x9D`) against `AppConstant.ELKRGBMode`.

## [1.3.0] - 2026-12-09
### Added
- **LotusLamp X / JACKYLED** (`0xfff0`/`0xfff3`), **Triones / Magic Home BLE**, **SP110E** (`0xffe0`/`0xffe1`), and **MohuanLED** (`0xeea0`/`0xee01`) support.
- Renamed project and app to **BLE LED Control** and added responsible-use notice.

## [1.2.0] - 2026-12-08
### Added
- Obsidian (`#0B0D10`) + Neon Lime (`#B7F300`) dark UI redesign and **HSV / RGB Color Picker**.
- Auto-stop BLE scan before `connectGatt`, notify subscription, and 3-attempt connection retry.

## [1.0.0] - 2026-12-07
### Added
- Initial release with **Govee / ihoment / Minger** 336-model catalog and GitHub Actions APK build.
