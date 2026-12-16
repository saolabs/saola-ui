// swift-tools-version: 5.9
import PackageDescription

let package = Package(
    name: "SaolaUI",
    platforms: [
        .iOS(.v17),
        .macOS(.v14),
    ],
    products: [
        .library(name: "SaolaUI", targets: ["SaolaUI"]),
    ],
    dependencies: [
        .package(path: "../saola-native/swift"),
    ],
    targets: [
        .target(
            name: "SaolaUI",
            dependencies: [
                .product(name: "SaolaNative", package: "swift"),
            ],
            path: "resources/swift/Sources/SaolaUI"
        ),
        .testTarget(
            name: "SaolaUITests",
            dependencies: ["SaolaUI"],
            path: "resources/swift/Tests/SaolaUITests"
        ),
    ]
)
