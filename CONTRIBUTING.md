# Contributing to BLE LED Control

Contributions are welcome! To add support for a new BLE LED controller:

1. **Identify the device** — record its advertised BLE device name prefix, Service UUID, and Write/Notify Characteristic UUIDs (e.g., via nRF Connect).
2. **Verify the packet format** — capture or document exact byte payloads for Power ON/OFF, RGB color, Brightness, White/CCT, Speed, and Scenes.
3. **Update the codebase**:
   - Add the prefix & `GoveeModelSpec(scheme, segments, brightnessMax)` in `app/src/main/java/com/govee/withoutapp/GoveeDeviceCatalog.kt`.
   - Implement packet builders in `app/src/main/java/com/govee/withoutapp/GoveePackets.kt`.
   - Register scan filters and GATT characteristic lookup in `app/src/main/java/com/govee/withoutapp/GoveeBleManager.kt`.
   - Add scene dialogs in `app/src/main/java/com/govee/withoutapp/MainActivity.kt` if the controller has built-in effects.
4. **Keep localization in sync** — add any new UI strings to `res/values/strings.xml` (English) and all translated `values-*/strings.xml` files.
5. **Test locally or via GitHub Actions** (`gradle assembleDebug --no-daemon`) before opening a Pull Request.
