# Changelog

## [1.4.0] - 2026-12-09
### Added
- **Multi-language support (8 languages, auto-selected by OS locale):** English (default), Ukrainian, Spanish, German, French, Polish, Portuguese, Simplified Chinese.
- **Additional BLE LED protocols:** BanlanX (`SP611E`, `SP601E`, `SP630E`, `SP511E`, `SP621E` with CRC-16/MODBUS), MiPow `PLAYBULB`, `SP105E`/`SP107E`/`SP108E`, `KS03~`, `BLEDOM`, `HiLighting`, `duoCo`, `Lotus`, `Zengge`, `SurpLife`, `MagicHue`, `iDeal LED` (`IDL-`/`ISP-`), `LED_DMX`.
- **Effect Speed slider** (`seekSpeed`) automatically displayed for controllers supporting speed (`MohuanLED`, `LotusLamp X`, `Triones`, `SP1xx`, `Playbulb`).
- **TV Camera Ambilight controls** for `MELK-TVLed` / `SXY-TVled` camera strips (Picker Mode, Camera Sync Request, CW/CCW Direction).
### Fixed
- Corrected `LOTUS_SCENES` names and hex IDs (`0x87`..`0x9D`) directly against `AppConstant.ELKRGBMode`.

## [1.3.0] - 2026-12-09
### Added
- **LotusLamp X / JACKYLED** (`ELK-*`, `MELK-*`, `ELBU-*`) `0000fff0/fff3` (`0x7E ... 0xEF`) support.
- **Triones / LEDBlue / LED-BLE** (`ff01`, `ffd5`, `ffd9`, `ffe9`, `ffe5`) & **SP110E** (`0000ffe0/ffe1`) support.
- **MohuanLED** (`BJ_LED*`, `0000eea0/ee01`, `0x69 0x96`) support.
- Renamed project and app to **BLE LED Control**.
- Added own-devices safety notice to README files.

## [1.2.0] - 2026-12-08
### Added
- Obsidian (`#0B0D10`) + Neon Lime (`#B7F300`) UI redesign with single-line uniform buttons.
- **HSV / RGB Color Picker** with 7-stop Hue spectrum and live dynamic Saturation/Value gradient bars.
- Auto-stop BLE scan before `connectGatt`, 2b10/fff4 notify subscription, and 3-attempt auto-retry on `status=147/133`.

## [1.0.0] - 2026-12-07
### Added
- Initial release with **Govee / ihoment / Minger** 336-model catalog (`GoveeDeviceCatalog`) and GitHub Actions APK build.
