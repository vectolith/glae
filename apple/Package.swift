// swift-tools-version:5.9
import PackageDescription

let package = Package(
    name: "VectolithUIUX",
    platforms: [.iOS("26.0"), .macOS("26.0")],
    products: [.library(name: "VectolithUIUX", targets: ["VectolithUIUX"])],
    targets: [
        .target(name: "VectolithUIUX"),
        .testTarget(name: "VectolithUIUXTests", dependencies: ["VectolithUIUX"])
    ]
)
