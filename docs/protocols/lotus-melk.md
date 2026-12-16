# LotusLamp X (`ELK-BLEDOM`) & MELK Symphony Protocol

Verified against the `com.szelk.ledlamppro` protocol definitions (`E1Achieve`, `BlePackagingDevice`, `DeviceName`).

## 1. GATT Endpoints & Device Prefixes

- **Service UUID:** `0000fff0-0000-1000-8000-00805f9b34fb`
- **Write Characteristic:** `0000fff3-0000-1000-8000-00805f9b34fb`
- **Notify Characteristic:** `0000fff4-0000-1000-8000-00805f9b34fb`
- **Standard RGB Prefixes (`lotus`):** `ELK-BLEDOM`, `ELK-BULB`, `ELK-LAMPL`, `ELBU-`, `JACKYLED`, `KS03`, `BLEDOM`, `HILIGHT`, `DUOCO`, `LOTUS`, `SHY-LAMPL`, `BYC-`, `CS-FANLED`, `HELK`, `GLX-`, `MHRS-`, `OY-RGBW`, `HX6-`, `HCW-`, `JSY-BT5V`, `AZUMI`, `MERKURY`, `THUNDEROBOT`, `LED CONSTELLATION`
- **Dual-White CCT Prefixes (`lotus_wct`):** `ELK-BLEDWCT`, `YD-BLEDW`, `EL#WCT`, `MELK-OC`
- **Symphony Addressable IC Prefixes (`melk`):** `MELK-`, `ELK-BLEDDM`, `SXY-`

---

## 2. 9-Byte Frame Format

```text
7E <len> <cmd> <b3> <b4> <b5> <b6> <b7> EF
```

| Action | Hex Payload | Notes |
|---|---|---|
| **Power ON** | `7E 07 04 FF 00 01 02 01 EF` | Official `E1Achieve` power-on frame |
| **Power OFF** | `7E 07 04 00 00 00 02 01 EF` | Official `E1Achieve` power-off frame |
| **Brightness (`1..100`)** | `7E 07 01 <pct> FF FF FF 00 EF` | Direct percentage `0x01..0x64` |
| **Effect Speed (`1..100`)** | `7E 07 02 <pct> FF FF FF 00 EF` | Direct percentage `0x01..0x64` |
| **Solid RGB Color** | `7E 07 05 03 <R> <G> <B> 10 EF` | 24-bit RGB |
| **Warm/Cold White (`lotus_wct`)** | `7E 07 05 02 <warm> <cold> 02 01 EF` | `warm + cold = 100` (`2000K..9000K`) |
| **Classic ELK Scene (`0x87..0x9D`)** | `7E 07 03 <modeId> 03 FF FF 00 EF` | 23 classic jump/crossfade/strobe modes |
| **Symphony IC Mode (`1..213`)** | `7E 07 03 <modeId> 06 FF FF 00 EF` | Addressable pixel chasing/curtain/water effects |
| **Symphony IC Scene (`1..28`)** | `7E 07 31 <sceneId> 07 FF FF 00 EF` | Curated multi-color Symphony ambient scenes |

---

## 3. TV Camera Ambilight Extensions (`MELK-TVLED` / `SXY-TVLED`)

Controllers containing `TVLED` in their BLE name expose additional optical sync commands:
- **Camera Picker Ambilight Mode:** `7E 05 31 01 07 FF FF 01 EF`
- **Strip Wiring Direction (CW / CCW):** `7E 04 C0 <00=CW | 01=CCW> FF FF FF FF EF`
- **Camera Sync Frame Request:** `AA BB 01 00 00 01 00 00 01 00 00 FF FF CC DD` (15 bytes)
