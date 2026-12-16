# Experimental iOS companion

The SwiftUI/CoreBluetooth source targets iOS 15+. It contains five public plaintext Govee profiles and explicit per-device selection. Unknown/encrypted profiles have no usable controls. No physical iOS testing or local Windows Xcode execution is claimed. Android readback, presets/groups/backups and diagnostic export parity is unfinished. See the [compatibility matrix](SUPPORTED_DEVICES.md) and [final report](audit/FINAL_REPORT.md).

## Build and test on macOS

Install Xcode and XcodeGen, then generate the project:

```sh
cd ios
xcodegen generate
xcodebuild -project BLELEDControl.xcodeproj -scheme BLELEDControl -destination 'platform=iOS Simulator,name=<installed iPhone simulator>' CODE_SIGNING_ALLOWED=NO test
xcodebuild -project BLELEDControl.xcodeproj -scheme BLELEDControl -configuration Release -sdk iphoneos -derivedDataPath build CODE_SIGNING_ALLOWED=NO CODE_SIGNING_REQUIRED=NO CODE_SIGN_IDENTITY="" build
```

Replace the simulator placeholder with an installed simulator name or ID. CI resolves an available iPhone simulator automatically and runs XCTest before unsigned device assembly. Generated Xcode projects, build directories, Payload folders and IPA artifacts stay out of Git.

The unsigned output requires maintainer/user signing before installation; this session creates no release or tag. Historic release artifacts do not validate the current source. Real CoreBluetooth permissions, adapter changes, backpressure, teardown/race behavior and physical execution require the [hardware procedure](HARDWARE_TESTING.md). GATT write completion is never physical execution confirmation.
