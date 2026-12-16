# Roadmap

No cloud, accounts, tracking or manufacturer credentials. Current publication is a conservative plaintext development snapshot, not a hardware-certified stable release.

## Implemented and software-validated

- Explicit device authorization and bounded serialized command queues on Android/iOS.
- Five public plaintext Govee profiles; unavailable features withheld rather than simulated.
- Android H6159 partial power/brightness/legacy RGB/raw-mode/firmware refresh with echo rejection.
- Android favorites, RGB presets, selected-device groups, bounded validated backup/restore and redacted diagnostics.
- Async row diffs, localized readouts, lifecycle cleanup, platform icon fallbacks/themed icon.
- Deterministic fake callback/write-gate tests, malformed/boundary tests and import validation.
- Debug/release builds, both unit variants, both lint variants, offline manifests and publication guards.

## Release blockers / next work

- Physical device/firmware qualification and macOS/Xcode/CoreBluetooth verification.
- Human review of historical crypto, vendor tables, effect builders and asset origins; excluded material is preserved privately, not erased from Git history.
- Reintroduce other vendors and encrypted support only after lawful public sources, provenance and exact model/version tests are established. Never extract/bypass manufacturer secrets.
- Qualified EE20, advanced AA05, RGBIC topology, CCT/music/video/scenes; no generic geometry/mask assumption.
- Continuous external-button state synchronization, persistent sessions with idle cleanup and timed group effects.
- iOS readback/configuration/diagnostic parity, full Android framework transport simulation and physical accessibility checks.
- Evaluate dependency upgrades against the pinned SDK 34 toolchain and hardware regression evidence; version-availability warnings remain visible.

A stable release/tag remains unauthorized pending hardware and provenance review. Existing signed releases/history are not changed by this source publication.
