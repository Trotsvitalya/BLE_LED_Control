# MohuanLED (`BJ_LED` / `BJ_LED_M`) Protocol

Verified against the decompiled `MohuanLED 1.4.6` Android package and `8none1/bj_led` reference implementation.

## 1. GATT Endpoints

- **Service UUID:** `0000eea0-0000-1000-8000-00805f9b34fb`
- **Write Characteristic:** `0000ee01-0000-1000-8000-00805f9b34fb` (`WRITE_WITHOUT_RESPONSE` preferred, fallback to first writable characteristic on `0xeea0`)
- **Advertised Prefixes:**
  - `mohuan`: `BJ_LED` (standard strips)
  - `mohuan_m`: `BJ_LED_M` (variant requiring opcode `0x06` for power-on)

---

## 2. Command Payloads (`0x69 0x96` Header)

| Command | Scheme | Hex Payload | Notes |
|---|---|---|---|
| **Power ON** | `mohuan` | `69 96 02 01 01` | 5 bytes |
| **Power ON** | `mohuan_m` | `69 96 06 01 01` | 5 bytes (`BJ_LED_M` hardware variant) |
| **Power OFF** | Both | `69 96 02 01 00` | 5 bytes |
| **Solid RGB Color** | Both | `69 96 05 02 <R> <G> <B>` | **7 bytes** (no trailing brightness byte) |
| **Brightness (`1..100%`)** | Both | `69 96 05 02 <R*p> <G*p> <B*p>` | Scales active RGB color locally |
| **Dynamic Effect & Speed** | Both | `69 96 03 <modeId> <speed>` | 5 bytes; `modeId = 0x00..0x15` (22 effects), `speed = 1 (fast)..10 (slow)` |

---

## 3. Built-in Dynamic Modes (`0x00..0x15`)

| ID | Effect Name | ID | Effect Name |
|---|---|---|---|
| `0x00` | Symmetric | `0x0B` | Rainbow |
| `0x01` | Forward | `0x0C` | 7-Color Strobe |
| `0x02` | Backward | `0x0D` | RGB Strobe |
| `0x03` | 7-Color Change | `0x0E` | Yellow-Purple-Cyan Strobe |
| `0x04` | RGB Jump | `0x0F` | Red Gradual + Flash |
| `0x05` | Yellow-Purple-Cyan Jump | `0x10` | Green Gradual + Flash |
| `0x06` | Red Breathing | `0x11` | Blue Gradual + Flash |
| `0x07` | Green Breathing | `0x12` | Yellow Gradual + Flash |
| `0x08` | Blue Breathing | `0x13` | Cyan Gradual + Flash |
| `0x09` | Yellow Breathing | `0x14` | Purple Gradual + Flash |
| `0x0A` | RG Crossfade | `0x15` | White Gradual + Flash |
