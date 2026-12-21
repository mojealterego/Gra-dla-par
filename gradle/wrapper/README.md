# Gradle Wrapper

The Gradle Wrapper scripts and `gradle-wrapper.jar` in this directory are sourced from the Gradle 8.9.0 release (Apache License 2.0).

- Upstream: https://github.com/gradle/gradle/tree/v8.9.0
- License: https://github.com/gradle/gradle/blob/v8.9.0/LICENSE
- Distribution: Gradle 8.9 binary distribution

The wrapper uses the Gradle 8.9 binary distribution. The Android Gradle Plugin 8.7.3 in this project requires Gradle 8.9.

The binary distribution SHA-256 is pinned in gradle-wrapper.properties and is verified by Gradle before use:
`d725d707bfabd4dfdc958c624003b3c80accc03f7037b5122c4b1d0ef15cecab`

The official Gradle 8.9 Wrapper JAR checksum published by Gradle is:
`498495120a03b9a6ab5d155f5de3c8f0d986a449153702fb80fc80e134484f17`.
