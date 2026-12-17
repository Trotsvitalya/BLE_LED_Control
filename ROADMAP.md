# Roadmap

Our long-term vision for **BLE LED Control** is to serve as the universal, privacy-first, open-source alternative to proprietary Bluetooth lighting apps.

---

## Short-Term (`v1.6`)

- [ ] **Ecosystem-Neutral Refactor (Android):** Gradually rename internal legacy classes (`GoveeBleManager` -> `BleLedManager`, `GoveePackets` -> `LedPackets`, `GoveeDeviceCatalog` -> `DeviceCatalog`) to mirror the iOS architecture while keeping `applicationId` intact for seamless user upgrades.
- [ ] **Favorites & Custom Device Nicknames:** Pin owned LED strips by MAC/UUID, assign room names (e.g. *Desk Strip*, *Bedroom Lamp*), and optionally hide unknown nearby devices.
- [ ] **Live Slider Throttling:** Optional live color/brightness preview while dragging sliders with smart `120 ms` BLE packet debouncing.

## Medium-Term (`v1.7 – v1.8`)

- [ ] **Interactive Per-Segment RGBIC Editor:** Visual segment strip/grid editor allowing individual colors per zone on `h60a6`, `h61a8`, `h6061`, and `h3010` controllers.
- [ ] **Persistent Optional GATT Sessions:** Toggle between "connect-on-command" mode and persistent open BLE connections for ultra-low-latency color wheels and phone-microphone audio reactivity.
- [ ] **Additional BLE Protocols:**
  - WLED BLE GATT & Cololight BLE controllers
  - Yeelight / Xiaomi Bedside BLE (unencrypted local mode)
  - Govee `encryptVersion = 2` (AES-GCM session support)

## Long-Term (`v2.0`)

- [ ] **Android Quick Settings Tile & Home Screen Widgets:** Instant 1-tap room power & preset scenes without opening the app.
- [ ] **F-Droid & IzzyOnDroid Packaging:** Reproducible FOSS release pipeline alongside GitHub Releases.
- [ ] **Import / Export Local Profiles:** Backup and restore saved device nicknames, room groups, and custom RGBIC presets as a local JSON file.
