# Supported Devices

`BLE LED Control` groups device compatibility into three clear tiers:

- **Tested** — Verified on physical hardware and/or full wire captures against vendor firmware.
- **Experimental** — Implemented from official decompiled protocol tables / community BLE specifications and verified in automated packet unit tests (`LedProtocolVerificationTest`), awaiting broader community hardware reports.
- **Planned** — Scheduled for upcoming releases (see [`ROADMAP.md`](../ROADMAP.md)).

---

## 1. Compatibility Matrix by Ecosystem

| Ecosystem / Brand | Advertised BLE Prefixes | Capabilities | Status |
|---|---|---|---|
| **Govee / ihoment / Minger** (Legacy RGB & Camera) | `ihoment_H6104`, `Govee_H6127`, `H6159`, `H6199`, `Minger_*` | Power, Brightness (`20..254`), RGB, HSV, CCT (`2000K–9000K`), Camera Video/Game, Mic Music, 21 Scenes | **Tested** |
| **Govee RGBIC & Encrypted AES** | `Govee_H70D2`, `H6076`, `H617A`, `H60A6` (`0xE7` `AES-ECB + RC4`) | Session Handshake, Power, Brightness, Per-Segment RGBIC Rainbow & Split Masks, CCT | **Tested** |
| **LotusLamp X / ELK-BLEDOM** | `ELK-BLEDOM`, `ELK-BULB`, `ELBU-`, `JACKYLED`, `KS03`, `BLEDOM`, `DUOCO` | Power, Brightness, RGB, HSV, Effect Speed (`1–100%`), 23 Built-in Dynamic Modes | **Tested** |
| **MELK Symphony & TVLED** | `MELK-OA*`, `ELK-BLEDDM`, `SXY-*`, `MELK-TVLED` | Power, Brightness, RGB, Effect Speed, 213 Addressable IC Modes, 28 Scenes, TV Camera Ambilight | **Tested** |
| **MohuanLED** | `BJ_LED`, `BJ_LED_M` | Power (`0x02`/`0x06`), 7-Byte RGB, Scaled Brightness, 22 Dynamic Effects, Speed | **Tested** |
| **Govee Expanded Catalog (392 SKUs)** | `H6006`, `H6188`, `H61A8`, `H6061` (Hexa Glide), `H70BC`/`H3010` (`0xA3`), `B708x`, `R617x` | Scheme-specific RGB/RGBIC masks, multi-frame `0xA3` units, `NumberUtil` brightness, relay/plug power modes | **Experimental** |
| **Lotus Dual-White (`BLEDWCT`)** | `ELK-BLEDWCT`, `YD-BLEDW`, `MELK-OC` | Warm/Cold white balance (`0x7E 07 05 02`), Brightness, Classic ELK modes | **Experimental** |
| **Triones / HappyLighting / Magic Home BLE** | `Triones*`, `LEDBlue*`, `LEDBLE*`, `QHM-*`, `Dream~*`, `HappyLighting`, `Zengge`, `SurpLife` | Power, RGB, Brightness, 20 Gradual/Crossfade/Strobe Scenes, Speed (`1..31`) | **Experimental** |
| **SP1xx Pixel Controllers** | `SP110E`, `SP105E`, `SP107E`, `SP108E` | Power, RGB, Brightness, Speed, Auto-Cycle (`0x06`), Presets `1..120` (`0x2C`) | **Experimental** |
| **BanlanX (`SP6xxE` / `SP511E`)** | `SP611E`, `SP601E`, `SP602E`, `SP608E`, `SP617E`, `SP620E`, `SP621E`, `SP630E`, `SP511E` | Variant-specific `0xA0`/`0xAA`/`0x88`/`0x53` Power, RGB, Brightness, Pixel Scenes & Music Reactive (`0xC9`) | **Experimental** |
| **MiPow Playbulb** | `PLAYBULB*`, `MIPOW*` | Dual-characteristic `0xfffc` 4-byte WRGB + `0xfffb` 8-byte Rainbow/Candle/Pulse/Flash & Speed | **Experimental** |
| **Govee AES-GCM v2 (`encryptVersion = 2`)** | Newer Wi-Fi+BLE Matter fixtures reporting `bgc[1] == 2` | Automatic plaintext fallback today; full AES-GCM v2 session planned | **Planned** |
| **WLED BLE / Corsican / Cololight BLE** | DIY ESP32 WLED BLE GATT & Cololight strips | Native WLED JSON-over-BLE & segment sync | **Planned** |

---

## 2. Reporting Hardware Verification

Tested a controller listed as **Experimental**? Open an issue or pull request with:
1. Advertised BLE device name (e.g. `SP611E` or `Govee_H6061_XXXX`)
2. Android or iOS version
3. Which controls (Power, RGB, Brightness, CCT, Scenes, Speed) worked as expected

See [`docs/protocols/README.md`](protocols/README.md) for wire-level specifications.
