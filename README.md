# ring-kotlin in Kotlin

[![GitHub link](https://img.shields.io/badge/GitHub-KotlinMania%2Fring--kotlin-blue.svg)](https://github.com/KotlinMania/ring-kotlin)
[![Maven Central](https://img.shields.io/maven-central/v/io.github.kotlinmania/ring-kotlin)](https://central.sonatype.com/artifact/io.github.kotlinmania/ring-kotlin)
[![Build status](https://img.shields.io/github/actions/workflow/status/KotlinMania/ring-kotlin/ci.yml?branch=main)](https://github.com/KotlinMania/ring-kotlin/actions)

This is a Kotlin Multiplatform line-by-line transliteration port of [`briansmith/ring`](https://github.com/briansmith/ring).

**Original Project:** This port is based on [`briansmith/ring`](https://github.com/briansmith/ring). All design credit and project intent belong to the upstream authors; this repository is a faithful port to Kotlin Multiplatform with no behavioural changes intended.

### Porting status

This is an **in-progress port** at its first step. The Kotlin here is the output of `rust-kotlin.kexe` over `ring` `0.17.14`, formatted with `ktlintFormat` and not edited by hand. This repository keeps no copy of the Rust crate: the same translation writes ring's own C, headers and assembly into `src/native/interop/cinterop/`. Its build runs and it does not compile yet. The goal is feature parity with the upstream Rust crate while providing a native Kotlin Multiplatform API. Where a Kotlin file carries a `// port-lint: source <path>` header, it names the upstream Rust file it was translated from, so the AST-distance tool can track provenance.

Measured with `./gradlew publicationCheck --continue --no-daemon` on a macOS host:

- Dependencies resolve. `libc-kotlin` and `windows-sys-kotlin` are declared for the Kotlin/Native source sets whose files import them (`project.dependencies.sourceSet.*` in `gradle.properties`); the others are in the common bundle. The JVM and JS run on Windows, Linux and macOS as well, and they get neither that code nor those dependencies yet: the code Rust compiles for one operating system or one architecture is written for Kotlin/Native targets only. That is a defect in what the translator writes, not a property of ring. Its `io.github.kotlinmania` dependencies are taken from Maven Local (`maven.properties`): `rust-lang-kotlin` 0.4.6, `libc-kotlin` 0.1.14, `windows-sys-kotlin` 0.1.4 and `untrusted-kotlin` 0.1.1 are published only there until Maven Central takes releases again.
- Features: ring's Cargo features `alloc` and `std` are named in `gradle.properties` (`project.features`), each for every platform, and `std` depends on `alloc` as in ring's `Cargo.toml`. The build has a compilation of each feature for each target. Android compiles a feature's code with the main code and reports 307 errors in `alloc`; on the other sixteen targets a feature's compilation waits for the main one, which fails first.
- Code for one architecture: a Kotlin/Native target compiles its own architecture's folder with its main code. The JVM, JS and Wasm, whose one artifact runs on both, have a build for each, named `aarch64` and `x86_64` beside the Cargo features in `gradle.properties`, and a consumer selects the one for the machine it runs on. Android compiles a feature with its main code, so one Android build holds one architecture: `aarch64` as configured, `x86_64` with `-Pproject.feature.aarch64.targets=jvm,js,wasmJs,wasmWasi -Pproject.feature.x86_64.targets=jvm,android,js,wasmJs,wasmWasi`.
- Bindings: 105 C-backed declarations, each an `expect` met by an `actual` on every platform, and every one calls C. 57 are in shared code and three in `alloc`, with their actuals under `src/features/alloc/ffi/`. The other 45 are for one architecture, 14 in `src/targets/aarch64` and 31 in `src/targets/x86_64`, with their actuals under that folder's `ffi/`. The cinterop definitions and the C wrapper build for all twelve native targets, and one Mac builds the JNI library and the N-API addon for macOS arm64, Linux x86_64, Linux arm64 and Windows x86_64, and the JNI library for Android, Debug and Release.
- ring's own C: the crate's 155 C sources, headers, assembly files and prebuilt objects are in `src/native/interop/cinterop/`, byte for byte as the crate ships them, with the licence that sits beside the fiat-crypto headers (`third_party/fiat/LICENSE`). A folder the C includes from (`include/`, `pregenerated/`) has its files at the top of that folder, where the build's one header path finds them; the rest keep their paths (`crypto/`, `third_party/`). Each of the 17 C files is compiled as a unit of its own, as Cargo compiles them, and for the architectures the crate's `build.rs` lists it for: `poly1305_arm.c` for 32-bit ARM alone, `curve25519_64_adx.c` for x86_64, `p256-nistz.c` for aarch64 and x86_64, `cpu_intel.c` and `crypto.c` for theirs, and four assembly files likewise. Every native target compiles the units (`csrc_*_wrapper.c`) and the 73 assembly files, Debug and Release, and `RingCsrc.def` links what the build makes of them. The twelve objects ring ships already assembled by NASM for Windows x86_64 are in `targets/mingw_x64/`, where the header of each says it belongs, and the build links them into the archive for that target as Cargo's build links them, in place of assembling. The five for 32-bit x86 Windows, which no Kotlin target is, keep their place and are linked nowhere. The JNI library compiles the same C from units of its own in `src/jvm/jvmMain/c/` (`csrc_*.c`), and the Node addon from the list in its `binding.gyp`.
- The bindings call that C, on the native targets, in the JNI library and in the Node addon: each generated wrapper declares the function it binds and calls it, and none looks a function of ring's up by name. A wrapper written for the `aarch64` or `x86_64` source set is compiled for that architecture alone, header and source. A function the Rust names for some architectures only is called for those: 43 are so, among them `x25519_scalar_mult_adx` (x86_64, not Windows) and `sha512_block_data_order_hw` (aarch64). Elsewhere the Rust has no call and the C no function, and the wrapper sets `ENOSYS`. On macOS arm64, Linux arm64 and Windows x86_64, with the library and the addon the build's own tasks made for it on a Mac, a JVM that calls the JNI functions gets the right results: one from `montgomery_inv.c`, one from the SHA-256 assembly, and the first AES-128-CTR block of NIST SP 800-38A from the vector-permutation AES, which is bound for each architecture apart. Node gets the first from the addon. On Linux x86_64 a small C program that loads the JNI library gets the first and the AES block; no JVM and no Node has loaded that platform's files. A Kotlin/Native program that calls the same two through the port's cinterop libraries gets the same on macOS arm64, on Linux arm64 and x86_64, and on Windows x86_64, where the second runs ring's NASM object. The port's own Kotlin does not call them yet, because it does not compile.
- The build engine is the template's. The JNI library and the addon are built for every desktop platform on one Mac, by toolchain: Kotlin/Native's clang, lld and sysroots for Linux and Windows, Xcode's clang for macOS. No Microsoft compiler is used. The workflows do the same in one macOS job and give the files to each platform's runner, which only tests them. A Linux or Windows machine still compiles the Kotlin/Native test programs it runs. On Windows x64 the addon is built from the C, the bindings and the twelve NASM objects its `binding.gyp` gives it there, with no assembly. There is no library or addon for Windows arm64: Kotlin/Native has no toolchain for it.
- The Kotlin does not compile on any of the seventeen targets. The common code reports about 1,415 errors on each target, and the platform source sets add their own: 3 in each platform's actuals, 128 in `x86_64Main`, 43 in `aarch64Main` (which Android compiles too), 17 in `appleMain`, 11 in `mingwMain`. They are the translator's to fix; no file here is to be edited by hand.
- No test is compiled or run. ktlint passes; detekt reports six findings; the Swift export smoke test fails.

---

## Upstream README — `briansmith/ring`

> The text below is reproduced and lightly edited from [`https://github.com/briansmith/ring`](https://github.com/briansmith/ring). It is the upstream project's own description and remains under the upstream authors' authorship; links have been rewritten to absolute upstream URLs so they continue to resolve from this repository.

THE SOFTWARE IS PROVIDED "AS IS" AND BRIAN SMITH AND THE AUTHORS DISCLAIM
ALL WARRANTIES WITH REGARD TO THIS SOFTWARE INCLUDING ALL IMPLIED WARRANTIES
OF MERCHANTABILITY AND FITNESS. IN NO EVENT SHALL BRIAN SMITH OR THE AUTHORS
BE LIABLE FOR ANY SPECIAL, DIRECT, INDIRECT, OR CONSEQUENTIAL DAMAGES OR ANY
DAMAGES WHATSOEVER RESULTING FROM LOSS OF USE, DATA OR PROFITS, WHETHER IN
AN ACTION OF CONTRACT, NEGLIGENCE OR OTHER TORTIOUS ACTION, ARISING OUT OF
OR IN CONNECTION WITH THE USE OR PERFORMANCE OF THIS SOFTWARE.


Most of the C and assembly language code in *ring* comes from BoringSSL. 
BoringSSL is a fork of OpenSSL. This quote from the BoringSSL README.md 
discouraging you from using it applies to this project:

> BoringSSL is a fork of OpenSSL that is designed to meet Google's needs.
>
> Although BoringSSL is an open source project, it is not intended for general
> use, as OpenSSL is. We don't recommend that third parties depend upon it.

This project was originally shared on GitHub in 2015 as an experiment. It was
put on crates.io shortly to help other people with their experiments. It is an
experiment.


Side Channels
-------------

See [SIDE-CHANNELS.md](https://github.com/briansmith/ring/blob/HEAD/SIDE-CHANNELS.md) for important information regarding
the limitations of the side channel mitigations in this project.


Toolchains & Targets
--------------------

Be especially weary about using toolchains (C compilers, etc.) or targets
that aren't supported by other projects, especially BoringSSL. The further you
are from using the same version of Clang that Chrome uses, the more weary you
should be.


Bug Reporting
-------------

For security vulnerabilities, see https://github.com/briansmith/ring/security/policy.

Please report bugs that aren't security vulnerabilities either as pull requests or as issues in
[the issue tracker](https://github.com/briansmith/ring/issues).



Release Notes
-------------
It is recommended that you review every commit in this project. Some
particularly noteworthy changes are noted in the [RELEASES.md](https://github.com/briansmith/ring/blob/HEAD/RELEASES.md). We could use some
help in making this better.

---

## About this Kotlin port

### Installation

Not yet published to Maven Central. Once it is, the coordinates are:

```kotlin
dependencies {
    implementation("io.github.kotlinmania:ring-kotlin:0.1.1")
}
```

The Kotlin package is `io.github.kotlinmania.ring`.

### Building

```bash
./gradlew build
./gradlew test
```

The build uses Kotlin `2.4.21` (`versions.kotlin` in `gradle.properties`). This port has not been built yet.

### Targets

The build configures the workspace's 17 targets:

- `jvm`
- `android`
- `js`
- `wasmJs`
- `wasmWasi`
- `macosArm64`
- `linuxX64`
- `linuxArm64`
- `mingwX64`
- `androidNativeArm64`
- `androidNativeX64`
- `iosArm64`
- `iosSimulatorArm64`
- `tvosArm64`
- `tvosSimulatorArm64`
- `watchosDeviceArm64`
- `watchosSimulatorArm64`

### Porting guidelines

See [AGENTS.md](AGENTS.md) for translator discipline, port-lint header convention, and Rust → Kotlin idiom mapping.

### License

This Kotlin port is distributed under the same `Apache-2.0 AND ISC` terms as the upstream [`briansmith/ring`](https://github.com/briansmith/ring). See [LICENSE](LICENSE) and [LICENSE-BoringSSL](LICENSE-BoringSSL) and [LICENSE-other-bits](LICENSE-other-bits) (and [NOTICE](NOTICE)) for the full text.

Original work copyrighted by the ring authors.  
Kotlin port: Copyright (c) 2026 Sydney Renee and The Solace Project.

### Acknowledgments

Thanks to the [`briansmith/ring`](https://github.com/briansmith/ring) maintainers and contributors for the original Rust implementation. This port reproduces their work in Kotlin Multiplatform; bug reports about upstream design or behavior should go to the upstream repository.
