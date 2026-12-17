# Govee / ihoment / Minger BLE Protocol

Covers **392 cataloged SKUs** (`Hxxxx`, `Bxxxx`, `Rxxxx`) across 8 packet schemes and optional `AES-ECB + RC4` session encryption.

## 1. GATT Endpoints

- **Primary Control Service:** `00010203-0405-0607-0809-0a0b0c0d1910`
- **Write Characteristic:** `00010203-0405-0607-0809-0a0b0c0d2b11` (`WRITE_WITHOUT_RESPONSE` preferred)
- **Notify Characteristic:** `00010203-0405-0607-0809-0a0b0c0d2b10` (CCCD `0x2902` enabled before handshake/commands)
- **BGC Info Characteristic:** `00010203-0405-0607-0809-0a0b0c0d2b12` (read-only encryption capability probe)
- **Minimum Reconnect Cooldown:** `1.15 s` between sequential GATT sessions on the same MAC/UUID (`status=147` / `status=133` mitigation).

---

## 2. 20-Byte Frame Layout & Checksum

Every standard Govee frame is exactly **20 bytes**:

```text
Byte 0      : Frame header (0x33 for control, 0xA3 for multi-packet units, 0xE7 for handshake)
Byte 1      : Command ID (0x01 Power, 0x04 Brightness, 0x05 Color/Scene/Music)
Bytes 2..18 : Command payload (zero-padded)
Byte 19     : XOR checksum = byte[0] ^ byte[1] ^ ... ^ byte[18]
```

---

## 3. Session Encryption (`0xE7` Handshake + `AES-ECB + RC4`)

Newer Govee controllers (such as `H70D2`, `H6076`, `H617A`) require encrypted frames. Encryption support is detected via:
1. **BLE Manufacturer Specific Data:** Company ID `0x88xx` where `(id & 0x40) != 0` (e.g. `0x8842`).
2. **BGC Info (`2b12`) Read:** `byte[0] in {1, 2}` and `byte[1] == 1` (`encryptVersion = 1`).

### Cipher Construction
- **Pre-Shared Key (PSK):** ASCII `"MakingLifeSmarte"` (16 bytes).
- **20-byte frame cipher:**
  - Bytes `0..15` (first 16-byte block): `AES-128-ECB` (`NoPadding`) with key `K`.
  - Bytes `16..19` (trailing 4 bytes): `RC4` stream cipher initialized fresh with the same 16-byte key `K`.
- **Official Test Vector (PSK):**
  - Plaintext: `33051501ff0000000000000000ff030000000021`
  - Ciphertext: `df1e6245a95b139c37d54413e6a61bb068ee407e`

### 2-Step `0xE7` Session Setup
1. **Step 1 (Host -> `2b11`):** `encrypt_psk(E7 01 <17 random bytes> <xor>)`
2. **Step 1 Reply (`2b10` -> Host):** Decrypt with `PSK`; verify `plain[0..1] == E7 01`; extract **16-byte `sessionKey = plain[2..18]`**.
3. **Step 2 (Host -> `2b11`):** `encrypt_psk(E7 02 <17 random bytes> <xor>)`
4. **Step 2 ACK (`2b10` -> Host):** Decrypt with `PSK`; verify `plain[0..1] == E7 02`.
5. **Application Frames:** Encrypt every 20-byte `0x33` / `0xA3` frame using `sessionKey`.

---

## 4. Power & Brightness Scaling

### Power (`cmd = 0x01` / `0x02` / `0x30`)
| `powerMode` | ON Payload | OFF Payload | Models |
|---|---|---|---|
| `standard` | `33 01 01 00...` | `33 01 00 00...` | Most LED strips, bulbs, icicle lights |
| `relay_outlet0` | `33 01 11 00...` | `33 01 10 00...` | Single-outlet smart plugs (`H5080`, `H5083`) |
| `relay_all` | `33 01 FF 00...` | `33 01 F0 00...` | Multi-outlet smart plugs (`H5082`, `H5086`) |
| `total_switch` | `33 02 01 00...` | `33 02 00 00...` | Dual-zone projector/night lights (`H6093`) |
| `light_switch` | `33 30 01 00...` | `33 30 00 00...` | Appliance sub-lights (`H7123`, `H7143`) |

### Brightness (`cmd = 0x04`)
Uses Govee's `NumberUtil.calculateProgress` scaling across each SKU's `(brightnessMin..brightnessMax)` range (`1..100`, `20..254`, or `6..254`):
```text
raw = round(min + ((percent - 1) * (max - min)) / 99.0)
Frame: 33 04 <raw> 00... <xor>
```

---

## 5. Color & Color Temperature Schemes

| Scheme | RGB Packet (`33 05 ...`) | CCT Packet (`2000K..9000K`) | Example SKUs |
|---|---|---|---|
| `legacy_02` | `33 05 02 R G B 00...` | `33 05 02 FF FF FF 01 tR tG tB 00...` | `H6104`, `H6127`, `H6159`, `H6199` |
| `h6006` | `33 05 0D R G B 00...` | `33 05 0D tR tG tB kHi kLo tR tG tB 00...` | `H6006`, `H6008`, `H6009` |
| `h6188` | `33 05 0D R G B 00...` | `33 05 0D FF FF FF kHi kLo tR tG tB 00...` | `H6188`, `H6003` |
| `h60a6` | `33 05 15 01 R G B 00 00 00 00 00 m0 m1 m2` | `33 05 15 01 FF FF FF kHi kLo tR tG tB m0 m1 m2` | `H70D2`, `H617A`, `H6076`, `H60A6` |
| `h61a8` | `33 05 0B R G B 00... mHi mLo` | Uses 71-entry Kelvin tint RGB via `0x0B` | `H61A0..H61A8`, `H619A..H619Z` |
| `h6061` | `33 05 15 01 R G B 00 00 m0 m1 m2 m3` | `33 05 15 01 tR tG tB kHi kLo m0 m1 m2 m3` | `H6061` Hexa Glide panels (up to 32 panels) |
| `h3010` | 3-frame `0xA3 00 01 02 6E 01 ...` + `0xA3 FF` + `33 05 15 00` | Same 3-frame `0xA3` unit with `kHi kLo` + `tR tG tB` | `H70BC`, `H60B0`, `H3010` |
| `kelvin_v9` | Maps warm/cool balance to CCT | `33 05 15 04 kHi kLo 00...` | Dedicated tunable-white fixtures |

### Camera Ambilight & Microphone Reactive Commands
- **Camera / Video Mode (`H6104`, `H6199`, `H6054`, `H605B`):** `33 05 00 <game:0|1> <part:0|1> 00... <xor>`
- **Classic Microphone (`0x01`):** `33 05 01 <mode> 00... <xor>`
- **Microphone Sensitivity (`0x05`):** `33 05 05 <mode> <sens> 00... <xor>`
- **Spectrum Music (`0x13`):** `33 05 13 <mode> <sens> 00... <xor>`

## H6159 state readback

Refresh state uses a read-only GATT session on the plaintext H6159 profile. The parser accepts 20-byte `AA` frames with a valid XOR checksum and reports only observed fields: power, raw brightness, explicit RGB for legacy color mode, raw mode and printable firmware. Each successful refresh displays the latest observation time. An ambiguous all-zero OFF response can match the request, so it remains unknown until a non-echo power response establishes evidence in the same session. A white-mode report clears RGB. No Kelvin or segment geometry is inferred. A write callback does not confirm physical execution.

Public protocol references: [model-qualified readback](https://github.com/Mezzle/govee-bluetooth/blob/fe954d3ba6914750febf7d363e4cb2d4ac829339/custom_components/govee_bluetooth/readback.py), [reply formats](https://github.com/Mezzle/govee-bluetooth/blob/fe954d3ba6914750febf7d363e4cb2d4ac829339/custom_components/govee_bluetooth/protocol.py), [power-query echo ambiguity](https://github.com/lasswellt/govee-homeassistant/blob/1bc6e2faf31da8b8fc8edb40083ee9e881a82919/custom_components/govee/api/ble_status.py).
