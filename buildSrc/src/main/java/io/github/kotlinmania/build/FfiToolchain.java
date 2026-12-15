package io.github.kotlinmania.build;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/// The compiler, linker, headers and libraries that make a JNI library or a Node addon for one desktop platform.
///
/// Linux and Windows are built with the clang and lld Kotlin/Native ships for this machine and with its GCC or
/// MinGW sysroot; macOS is built with Xcode's clang. Every command names its platform, so what is built does not
/// depend on the machine that builds it. A machine of the platform is needed only to run the tests.
///
/// @param platform the platform the commands build for
/// @param cc the start of a command that compiles C or assembly, or links C
/// @param cxx the start of a command that compiles or links C++
/// @param linkFlags what a command that links adds
public record FfiToolchain(Platform platform, List<String> cc, List<String> cxx, List<String> linkFlags) {
    /// A desktop platform a JVM or a Node runs on.
    public enum Platform {
        MACOS_ARM64("macos-aarch64", "macos_arm64", "darwin", "arm64"),
        LINUX_X64("linux-x86_64", "linux_x64", "linux", "x64"),
        LINUX_ARM64("linux-aarch64", "linux_arm64", "linux", "arm64"),
        MINGW_X64("windows-x86_64", "mingw_x64", "win32", "x64");

        private final String slug;
        private final String konanTarget;
        private final String nodePlatform;
        private final String nodeArchitecture;

        Platform(String slug, String konanTarget, String nodePlatform, String nodeArchitecture) {
            this.slug = slug;
            this.konanTarget = konanTarget;
            this.nodePlatform = nodePlatform;
            this.nodeArchitecture = nodeArchitecture;
        }

        /// The `<os>-<architecture>` name of the folder its library has in a package.
        public String slug() {
            return slug;
        }

        /// Its Kotlin/Native name, which also names the folder of the objects a crate ships assembled for it.
        public String konanTarget() {
            return konanTarget;
        }

        /// The Kotlin target's name as a task name ends with it: `LinuxX64`.
        public String taskSuffix() {
            StringBuilder suffix = new StringBuilder();
            for (String part : konanTarget.split("_")) {
                suffix.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
            }
            return suffix.toString();
        }

        /// What Node calls it in `process.platform`.
        public String nodePlatform() {
            return nodePlatform;
        }

        /// What Node calls its processor in `process.arch`.
        public String nodeArchitecture() {
            return nodeArchitecture;
        }

        public boolean isMac() {
            return this == MACOS_ARM64;
        }

        public boolean isWindows() {
            return this == MINGW_X64;
        }

        public boolean isArm64() {
            return nodeArchitecture.equals("arm64");
        }

        /// The file name of a JNI library on this platform.
        public String jniLibraryName(String ffiNameLower) {
            return isWindows() ? ffiNameLower + "_jni.dll" : "lib" + ffiNameLower + (isMac() ? "_jni.dylib" : "_jni.so");
        }

        /// The platform with this slug.
        ///
        /// @throws IllegalArgumentException if no platform has it
        public static Platform ofSlug(String slug) {
            for (Platform platform : values()) {
                if (platform.slug.equals(slug)) {
                    return platform;
                }
            }
            throw new IllegalArgumentException("Unsupported FFI platform '" + slug
                + "' (expected macos-aarch64, linux-x86_64, linux-aarch64, or windows-x86_64)");
        }

        /// The platform this build runs on, or null when it is none of these.
        public static Platform current() {
            String slug = hostSlug();
            for (Platform platform : values()) {
                if (platform.slug.equals(slug)) {
                    return platform;
                }
            }
            return null;
        }

        /// Whether a toolchain on this machine builds for this platform.
        ///
        /// The machines and platforms are the ones the native wrapper archives are built on and for: a Mac builds
        /// for all of them, Linux x86_64 for Linux, and Windows x86_64 for Windows. Kotlin/Native has no compiler
        /// for Linux arm64 machines, which only run tests.
        public boolean isBuiltHere() {
            String host = hostSlug();
            if (isMac()) {
                return host.startsWith("macos-");
            }
            return switch (host) {
                case "macos-aarch64" -> true;
                case "linux-x86_64" -> !isWindows();
                case "windows-x86_64" -> isWindows();
                default -> false;
            };
        }
    }

    /// One archive of Kotlin/Native's dependencies.
    ///
    /// @param name the folder the archive unpacks to
    /// @param path where the archive is, under Kotlin/Native's download address
    public record Dependency(String name, String path) {
        /// The archive that unpacks to a folder of its own name.
        static Dependency archive(String name) {
            return new Dependency(name, name + ".tar.gz");
        }
    }

    private static final Dependency MINGW_SYSROOT = Dependency.archive("msys2-mingw-w64-x86_64-2");
    private static final Dependency LINUX_X64_GCC =
        Dependency.archive("x86_64-unknown-linux-gnu-gcc-8.3.0-glibc-2.19-kernel-4.9-2");
    private static final Dependency LINUX_ARM64_GCC =
        Dependency.archive("aarch64-unknown-linux-gnu-gcc-8.3.0-glibc-2.25-kernel-4.9-2");

    /// The archives a platform's toolchain is made of on this machine. macOS has none: its compiler is Xcode's.
    ///
    /// @throws IllegalStateException if this machine has no toolchain for the platform
    public static List<Dependency> dependencies(Platform platform) {
        if (!platform.isBuiltHere()) {
            throw new IllegalStateException("No toolchain on " + hostSlug() + " builds for " + platform.slug());
        }
        return switch (platform) {
            case MACOS_ARM64 -> List.of();
            case LINUX_X64 -> List.of(llvm(), LINUX_X64_GCC);
            case LINUX_ARM64 -> List.of(llvm(), LINUX_ARM64_GCC);
            case MINGW_X64 -> List.of(llvm(), MINGW_SYSROOT);
        };
    }

    /// The toolchain for a platform, from the folders its dependencies are in.
    ///
    /// @param platform the platform to build for
    /// @param directory finds the folder of one of `dependencies(platform)`
    /// @throws IllegalStateException if this machine has no toolchain for the platform
    public static FfiToolchain of(Platform platform, Function<Dependency, File> directory) {
        if (platform.isMac()) {
            dependencies(platform);
            return new FfiToolchain(platform, List.of("xcrun", "-sdk", "macosx", "clang", "-arch", "arm64"),
                List.of("xcrun", "-sdk", "macosx", "clang++", "-arch", "arm64"), List.of());
        }
        List<File> directories = dependencies(platform).stream().map(directory).toList();
        File compilers = new File(directories.get(0), "bin");
        File sysroot = directories.get(1);
        List<String> target = new ArrayList<>();
        List<String> link = new ArrayList<>(List.of("-fuse-ld=lld"));
        if (platform.isWindows()) {
            target.addAll(List.of("--target=x86_64-w64-mingw32", "--sysroot=" + sysroot.getAbsolutePath()));
            // The C++ library, libgcc and winpthread go into the library: Windows has none of them.
            link.add("-static");
        } else {
            String triple = platform.isArm64() ? "aarch64-unknown-linux-gnu" : "x86_64-unknown-linux-gnu";
            target.addAll(List.of("--target=" + triple, "--gcc-toolchain=" + sysroot.getAbsolutePath(),
                "--sysroot=" + new File(sysroot, triple + "/sysroot").getAbsolutePath()));
        }
        return new FfiToolchain(platform, command(compilers, "clang", target), command(compilers, "clang++", target), link);
    }

    private static List<String> command(File compilers, String compiler, List<String> target) {
        List<String> command = new ArrayList<>(List.of(new File(compilers, compiler).getAbsolutePath()));
        command.addAll(target);
        return command;
    }

    /// The LLVM distribution of the Kotlin/Native release the build uses, for this machine.
    private static Dependency llvm() {
        return switch (hostSlug()) {
            case "macos-aarch64" -> new Dependency("llvm-21-aarch64-macos-essentials-97",
                "resources/llvm/21-aarch64-macos/llvm-21-aarch64-macos-essentials-97.tar.gz");
            case "linux-x86_64" -> new Dependency("llvm-21-x86_64-linux-essentials-116",
                "resources/llvm/21-x86_64-linux/llvm-21-x86_64-linux-essentials-116.tar.gz");
            case "windows-x86_64" -> new Dependency("llvm-21-x86_64-windows-essentials-150",
                "resources/llvm/21-x86_64-windows/llvm-21-x86_64-windows-essentials-150.zip");
            default -> throw new IllegalStateException("Kotlin/Native has no compiler for " + hostSlug());
        };
    }

    private static String hostSlug() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        String architecture = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT);
        return (os.contains("windows") ? "windows" : os.contains("mac") ? "macos" : "linux") + "-" + switch (architecture) {
            case "aarch64", "arm64" -> "aarch64";
            case "amd64", "x86_64" -> "x86_64";
            default -> architecture;
        };
    }
}
