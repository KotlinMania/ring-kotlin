# ring-kotlin in Kotlin

[![GitHub link](https://img.shields.io/badge/GitHub-KotlinMania%2Fring--kotlin-blue.svg)](https://github.com/KotlinMania/ring-kotlin)
[![Maven Central](https://img.shields.io/maven-central/v/io.github.kotlinmania/ring-kotlin)](https://central.sonatype.com/artifact/io.github.kotlinmania/ring-kotlin)
[![Build status](https://img.shields.io/github/actions/workflow/status/KotlinMania/ring-kotlin/ci.yml?branch=main)](https://github.com/KotlinMania/ring-kotlin/actions)

This is a Kotlin Multiplatform line-by-line transliteration port of [`briansmith/ring`](https://github.com/briansmith/ring).

**Original Project:** This port is based on [`briansmith/ring`](https://github.com/briansmith/ring). All design credit and project intent belong to the upstream authors; this repository is a faithful port to Kotlin Multiplatform with no behavioural changes intended.

### Porting status

This is an **in-progress port** at its first step. The Kotlin here is the unedited first pass of `rust-kotlin.kexe` over `ring` `0.17.14`, whose source is in `tmp/ring-0.17.14/`. It has not been built or tested. The goal is feature parity with the upstream Rust crate while providing a native Kotlin Multiplatform API. Where a Kotlin file carries a `// port-lint: source <path>` header, it names the upstream Rust file it was translated from, so the AST-distance tool can track provenance.

- `src/rand.rs` has no Kotlin: the translator crashes on it (board card `t_aad662e7`).
- The 76 C functions ring declares through `prefixed_extern!` have no foreign declarations, actuals or C companions; the Kotlin keeps their call sites (board card `t_af38ac41`). Ring's own C and assembly sources are not built here.
- Upstream dependencies with no Kotlin port in the workspace yet: `untrusted`.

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
