#if canImport(Testing)
import Testing
import Ring

@Suite("Ring Swift Export Tests")
struct RingExportTests {
    @Test("Ring swift module imported cleanly")
    func testSwiftModuleLoads() throws {
        #expect(Bool(true), "Ring swift module imported cleanly")
    }
}
#elseif canImport(XCTest)
import XCTest
import Ring

final class RingExportTests: XCTestCase {
    func testSwiftModuleLoads() throws {
        XCTAssertTrue(true, "Ring swift module imported cleanly")
    }
}
#endif
