import XCTest
@testable import BLELEDControl
final class ProtocolSafetyTests: XCTestCase {
    func testCuratedProfilesAndBoundaryDetection() {
        XCTAssertEqual(DeviceCatalog.specs.count, 5)
        XCTAssertEqual(DeviceCatalog.extractSku(name: "Govee_H6159_ABCD"), "H6159")
        XCTAssertNil(DeviceCatalog.extractSku(name: "BRIGHTLIGHT"))
        XCTAssertFalse(DeviceSupport.forName("H1270").controllable)
        XCTAssertFalse(DeviceSupport.forName("SP611E").controllable)
    }
    func testPlaintextLegacyVector() {
        let frame = LedPackets.colorFramesForSpec(r: 255, g: 0, b: 0, spec: DeviceCatalog.specFor(name: "H6159"))[0]
        XCTAssertEqual(frame.map { String(format: "%02x", $0) }.joined(), "330502ff000000000000000000000000000000cb")
        XCTAssertEqual(frame.reduce(UInt8(0), ^), 0)
    }
    func testEncryptedAndMalformedRequirementsAreRejected() {
        XCTAssertFalse(GoveeEncryptionPolicy.permitsPlaintext(nil))
        XCTAssertFalse(GoveeEncryptionPolicy.permitsPlaintext(Data([1,1])))
        XCTAssertFalse(GoveeEncryptionPolicy.permitsPlaintext(Data([3,0])))
        XCTAssertTrue(GoveeEncryptionPolicy.permitsPlaintext(Data([1,0])))
    }
}
