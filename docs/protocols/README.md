# BLE Protocol Specifications

`BLE LED Control` communicates directly with Bluetooth Low Energy (BLE) lighting controllers over local GATT characteristics — without cloud brokers, accounts, or vendor SDKs.

All protocol implementations are cross-verified across:
- **Android (`Kotlin`):** [`GoveePackets.kt`](../../app/src/main/java/com/govee/withoutapp/GoveePackets.kt), [`GoveeCrypto.kt`](../../app/src/main/java/com/govee/withoutapp/GoveeCrypto.kt), [`GoveeDeviceCatalog.kt`](../../app/src/main/java/com/govee/withoutapp/GoveeDeviceCatalog.kt)
- **iOS 15+ (`Swift`):** [`LedPackets.swift`](../../ios/BLELEDControl/Protocols/LedPackets.swift), [`GoveeCrypto.swift`](../../ios/BLELEDControl/Protocols/GoveeCrypto.swift), [`DeviceCatalog.swift`](../../ios/BLELEDControl/Models/DeviceCatalog.swift)
- **Automated JVM Test Suite:** [`LedProtocolVerificationTest.kt`](../../app/src/test/java/com/govee/withoutapp/LedProtocolVerificationTest.kt)

---

## GATT Service & Characteristic Overview

| Ecosystem | Service UUID | Write Characteristic | Notify / Info Characteristic | Frame Format |
|---|---|---|---|---|
| **Govee / ihoment / Minger** | `00010203-0405-0607-0809-0a0b0c0d1910` | `...2b11` (Write Without Response) | `...2b10` (Notify), `...2b12` (BGC Info) | 20-byte `0x33`/`0xA3` + XOR checksum (optional `AES-ECB + RC4` session) |
| **LotusLamp X / ELK-BLEDOM** | `0000fff0-0000-1000-8000-00805f9b34fb` | `0000fff3-...` | `0000fff4-...` | 9-byte `7E <len> <cmd> ... EF` |
| **MELK Symphony** | `0000fff0-0000-1000-8000-00805f9b34fb` | `0000fff3-...` | `0000fff4-...` | 9-byte `7E 07 <03/31> ... EF` (+ 15-byte `AA BB ... CC DD` camera sync) |
| **MohuanLED (`BJ_LED`)** | `0000eea0-0000-1000-8000-00805f9b34fb` | `0000ee01-...` | — | 5–7 byte `69 96 <type> ...` |
| **Triones / HappyLighting** | `0000ffd5-...` / `0000ffe5-...` | `ffd9` / `ffe9` / `ff01` | — | 3–7 byte `CC..33`, `56..AA`, `BB..44` |
| **SP110E / SP105E / SP107E** | `0000ffe0-0000-1000-8000-00805f9b34fb` | `0000ffe1-...` | — | 4-byte `[p0, p1, p2, opcode]` |
| **BanlanX (`SP6xxE`)** | `0000ffe0-...` / `0000e0ff-...` | `0000ffe1-...` | — | `0xA0` (`SP611E`), `0xAA` (`SP601E`), `0x88` (`SP60xE`), `0x53` (`SP630E`) |
| **MiPow Playbulb** | `0000ff02-0000-1000-8000-00805f9b34fb` | `0000fffc-...` (Color) / `0000fffb-...` (Effects) | — | 4-byte `[W, R, G, B]` on `fffc`, 8-byte effect frame on `fffb` |

---

## Detailed Protocol Documents

1. [**Govee / ihoment / Minger (`0x33`, `0xA3`, `0xE7` AES+RC4)**](govee.md)
2. [**LotusLamp X (`ELK-BLEDOM`) & MELK Symphony (`0x7E ... 0xEF`)**](lotus-melk.md)
3. [**MohuanLED (`BJ_LED` / `BJ_LED_M`, `0x69 0x96`)**](mohuan-bjled.md)
4. [**Triones, SP110E, BanlanX (`SP6xxE`), and MiPow Playbulb**](triones-sp-banlanx-playbulb.md)
