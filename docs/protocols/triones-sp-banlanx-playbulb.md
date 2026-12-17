# Triones, SP110E, BanlanX (`SP6xxE`), and MiPow Playbulb Protocols

## 1. Triones / HappyLighting / Magic Home BLE (`triones`)

- **Services:** `0000ffd5-...`, `0000ffe5-...`
- **Write Characteristics (probed in order):** `ffd9`, `ffe9`, `ff01`, `ffd5`, `ffe5`
- **Recognized Prefixes:** `TRIONES`, `LEDBLUE`, `LEDBLE`, `DREAM~`, `QHM-`, `LEDNET`, `HAPPYLIGHTING`, `ZENGGE`, `SURPLIFE`, `MAGICHUE`, `LED_DMX`, `DMX-`, `IDL-`, `ISP-`, `IDEAL`

| Action | Hex Payload |
|---|---|
| **Power ON / OFF** | `CC 23 33` (ON) / `CC 24 33` (OFF) |
| **Solid RGB Color** | `56 <R> <G> <B> 00 F0 AA` |
| **Built-in Scene (`0x25..0x38`) & Speed (`1..31`)** | `BB <modeId> <speed> 44` (`1` = fastest, `31` = slowest) |

---

## 2. SP110E / SP105E / SP107E / SP108E Pixel Controllers (`sp110e`)

- **Service / Write Characteristic:** `0000ffe0-...` -> `0000ffe1-...`
- **4-Byte Frame Layout:** `<b0> <b1> <b2> <opcode>`

| Action | Hex Payload |
|---|---|
| **Power ON / OFF** | `00 00 00 AA` (ON) / `00 00 00 AB` (OFF) |
| **Brightness (`1..255`)** | `<bri> 00 00 2A` |
| **Effect Speed (`1..255`)** | `<spd> 00 00 03` |
| **Solid RGB Color** | `<R> <G> <B> 1E` |
| **Auto-Cycle All 120 Effects** | `00 00 00 06` |
| **Select Preset (`1..120`)** | `<mode:0x01..0x78> 00 00 2C` |

---

## 3. BanlanX Controllers (`SP611E`, `SP601E`, `SP602E`/`SP608E`, `SP630E`)

- **Services:** `0000ffe0-...` or `0000e0ff-...` (`SP630E`) -> Write Characteristic `0000ffe1-...`

| Variant | Models | Power ON / OFF | Solid RGB (`100%` Bri) | Brightness | Effect / Scene | Speed (`1..10`) |
|---|---|---|---|---|---|---|
| `banlanx` | `SP611E`, `SP617E`, `SP620E`, `SP621E`, `SP511E` | `A0 62 01 <01\|00>` | `A0 69 04 <R> <G> <B> FF` | `A0 66 01 <1..255>` | `A0 63 01 <fx>` | `A0 67 01 <1..10>` |
| `banlanx601` | `SP601E` | `AA 22 02 01 <01\|00>` | `AA 29 05 01 <R> <G> <B> FF` | `AA 25 02 01 <1..255>` | `AA 23 02 01 <fx>` | `AA 26 02 01 <1..10>` |
| `banlanx60x` | `SP602E`, `SP608E` | `88 82 02 FF <01\|00>` | `88 89 05 FF <R> <G> <B> FF` | `88 85 02 FF <1..255>` | `88 83 02 FF <fx>` | `88 86 02 FF <1..10>` |
| `banlanx630` | `SP630E` | `53 50 00 01 00 01 <01\|00>` | `53 52 00 01 00 04 <R> <G> <B> FF` | `53 51 00 01 00 01 <1..255>` | `53 53 00 01 00 01 <fx>` | — |

---

## 4. MiPow Playbulb (`playbulb`)

Playbulb devices expose two distinct GATT characteristics on service `0000ff02-0000-1000-8000-00805f9b34fb`:

1. **Solid WRGB Characteristic (`0000fffc-...`, 4 bytes):**
   - Format: `[White, Red, Green, Blue]`
   - Power ON (warm white): `FF 00 00 00`
   - Power OFF: `00 00 00 00`
   - Solid RGB: `00 <R> <G> <B>`
2. **Dynamic Effect Characteristic (`0000fffb-...`, 8 bytes):**
   - Format: `[White, Red, Green, Blue, EffectMode, 0x00, Speed, 0x00]`
   - `EffectMode`: `0x00` Flash, `0x01` Pulse, `0x02` Rainbow Jump, `0x03` Rainbow Fade, `0x04` Candle Flicker (`Speed`: lower value = faster transition).
