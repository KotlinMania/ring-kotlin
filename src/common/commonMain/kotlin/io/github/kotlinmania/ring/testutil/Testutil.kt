// port-lint: source testutil.rs
package io.github.kotlinmania.ring.testutil

import io.github.kotlinmania.ring.bits.BitLength
import io.github.kotlinmania.ring.digest.Algorithm
import io.github.kotlinmania.ring.digest.SHA1_FOR_LEGACY_USE_ONLY
import io.github.kotlinmania.ring.digest.SHA256
import io.github.kotlinmania.ring.digest.SHA384
import io.github.kotlinmania.ring.digest.SHA512
import io.github.kotlinmania.ring.digest.SHA512_256
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.rand.SecureRandom
import io.github.kotlinmania.rustlang.alloc.alloc.Global
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.alloc.vec.new
import io.github.kotlinmania.rustlang.alloc.vec.withCapacity
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.error.Error
import io.github.kotlinmania.rustlang.core.mem.AddressableLocal
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.NativeHandleTypeLayout
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.num.rustFromStrRadixUsize
import io.github.kotlinmania.rustlang.core.ops.range.RangeInclusive
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.chunks
import io.github.kotlinmania.rustlang.core.slice.get
import io.github.kotlinmania.rustlang.core.slice.set
import io.github.kotlinmania.rustlang.core.toUsize

// Testing framework.
//
// Unlike the rest of *ring*, this testing framework uses panics pretty
// liberally. It was originally designed for internal use--it drives most of
// *ring*'s internal tests, and so it is optimized for getting *ring*'s tests
// written quickly at the expense of some usability. The documentation is
// lacking. The best way to learn it is to look at some examples. The digest
// tests are the most complicated because they use named sections. Other tests
// avoid named sections and so are easier to understand.
//
// # Examples
//
// ## Writing Tests
//
// Input files look like this:
//
// ```text
// # This is a comment.
//
// HMAC = SHA1
// Input = "My test data"
// Key = ""
// Output = 61afdecb95429ef494d61fdee15990cabf0826fc
//
// HMAC = SHA256
// Input = "Sample message for keylen<blocklen"
// Key = 000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F
// Output = A28CF43130EE696A98F14A37678B56BCFCBDD9E5CF69717FECF5480F0EBDF790
// ```
//
// Test cases are separated with blank lines. Note how the bytes of the `Key`
// attribute are specified as a quoted string in the first test case and as
// hex in the second test case; you can use whichever form is more convenient
// and you can mix and match within the same file. The empty sequence of bytes
// can only be represented with the quoted string form (`""`).
//
// Here's how you would consume the test data:
//
// ```ignore
// use ring.test;
//
// test.run(test.testVectorFile("hmacTests.txt"), |section, testCase| {
//     assertEq(section, ""); // This test doesn't use named sections.
//
//     let digestAlg = testCase.consumeDigestAlg("HMAC");
//     let input = testCase.consumeBytes("Input");
//     let key = testCase.consumeBytes("Key");
//     let output = testCase.consumeBytes("Output");
//
//     // Do the actual testing here
// });
// ```
//
// Note that `consumeDigestAlg` automatically maps the string "SHA1" to a
// reference to `digest.SHA1_FOR_LEGACY_USE_ONLY`, "SHA256" to
// `digest.SHA256`, etc.
//
// ## Output When a Test Fails
//
// When a test case fails, the framework automatically prints out the test
// case. If the test case failed with a panic, then the backtrace of the panic
// will be printed too. For example, let's say the failing test case looks
// like this:
//
// ```text
// Curve = P-256
// a = 2b11cb945c8cf152ffa4c9c2b1c965b019b35d0b7626919ef0ae6cb9d232f8af
// b = 18905f76a53755c679fb732b7762251075ba95fc5fedb60179e730d418a9143c
// r = 18905f76a53755c679fb732b7762251075ba95fc5fedb60179e730d418a9143c
// ```
// If the test fails, this will be printed (if `$ RUST_BACKTRACE` is `1`):
//
// ```text
// src/exampleTests.txt: Test panicked.
// Curve = P-256
// a = 2b11cb945c8cf152ffa4c9c2b1c965b019b35d0b7626919ef0ae6cb9d232f8af
// b = 18905f76a53755c679fb732b7762251075ba95fc5fedb60179e730d418a9143c
// r = 18905f76a53755c679fb732b7762251075ba95fc5fedb60179e730d418a9143c
// thread `exampleTest` panicked at Test failed.', src\testutil:206
// stack backtrace:
//    0:     0x7ff654a05c7c - std.rt.langStart.h61f4934e780b4dfc
//    1:     0x7ff654a04f32 - std.rt.langStart.h61f4934e780b4dfc
//    2:     0x7ff6549f505d - std.panicking.rustPanicWithHook.hfe203e3083c2b544
//    3:     0x7ff654a0825b - rustBeginUnwind
//    4:     0x7ff6549f63af - std.panicking.beginPanicFmt.h484cd47786497f03
//    5:     0x7ff654a07e9b - rustBeginUnwind
//    6:     0x7ff654a0ae95 - core.panicking.panicFmt.h257ceb0aa351d801
//    7:     0x7ff654a0b190 - core.panicking.panic.h4bb1497076d04ab9
//    8:     0x7ff65496dc41 - fromFile<closure>
//                         at C:\Users\Example\example\<core macros>:4
//    9:     0x7ff65496d49c - exampleTest
//                         at C:\Users\Example\example\src\example.rs:652
//   10:     0x7ff6549d192a - test.stats.Summary.new.ha139494ed2e4e01f
//   11:     0x7ff6549d51a2 - test.stats.Summary.new.ha139494ed2e4e01f
//   12:     0x7ff654a0a911 - _rust_maybe_catch_panic
//   13:     0x7ff6549d56dd - test.stats.Summary.new.ha139494ed2e4e01f
//   14:     0x7ff654a03783 - std.sys.thread.Thread.new.h2b08da6cd2517f79
//   15:     0x7ff968518101 - BaseThreadInitThunk
// ```
//
// Notice that the output shows the name of the data file
// (`src / exampleTests.txt`), the test inputs that led to the failure, and the
// stack trace to the line in the test code that panicked: entry 9 in the
// stack trace pointing to line 652 of the file `example.rs`.

/**
 * `compileTimeAssertClone<T>();` fails to compile if `T` doesn't
 * implement `Clone`.
 */
public fun <T> compileTimeAssertClone() {}

/**
 * `compileTimeAssertCopy<T>();` fails to compile if `T` doesn't
 * implement `Copy`.
 */
public fun <T> compileTimeAssertCopy() {}

/**
 * `compileTimeAssertEq<T>();` fails to compile if `T` doesn't
 * implement `Eq`.
 */
public fun <T> compileTimeAssertEq() {}

/**
 * `compileTimeAssertSend<T>();` fails to compile if `T` doesn't
 * implement `Send`.
 */
public fun <T> compileTimeAssertSend() {}

/**
 * `compileTimeAssertSync<T>();` fails to compile if `T` doesn't
 * implement `Sync`.
 */
public fun <T> compileTimeAssertSync() {}

/**
 * `compileTimeAssertStdErrorError<T>();` fails to compile if `T`
 * doesn't implement `std.error.Error`.
 */
public fun <T : Error> compileTimeAssertStdErrorError() {}

/**
 * A test case. A test case consists of a set of named attributes. Every
 * attribute in the test case must be consumed exactly once; this helps catch
 * typos and omissions.
 *
 * Requires the `alloc` default feature to be enabled.
 */
public open class TestCase internal constructor(
    attributesCtorArg: Vec<Triple<RustAllocString, RustAllocString, Boolean>, Global>,
) {
    public var attributes: Vec<Triple<RustAllocString, RustAllocString, Boolean>, Global> = attributesCtorArg
        internal set

    override fun toString(): String = "TestCase { attributes: $attributes }"

    /**
     * Maps the string "true" to true and the string "false" to false.
     */
    public open fun consumeBool(key: String): Boolean =
        when (val matchVal = this.consumeString(key).asRef()) {
            "true" -> true
            "false" -> false
            else -> {
                val s = matchVal
                error("Invalid bool value: $s")
            }
        }

    /**
     * Maps the strings "SHA1", "SHA256", "SHA384", and "SHA512" to digest
     * algorithms, maps "SHA224" to `None`, and panics on other (erroneous)
     * inputs. "SHA224" is mapped to None because *ring* intentionally does
     * not support SHA224, but we need to consume test vectors from NIST that
     * have SHA224 vectors in them.
     */
    public open fun consumeDigestAlg(key: String): Algorithm? {
        val name = this.consumeString(key)
        return when (name.asRef()) {
            "SHA1" -> SHA1_FOR_LEGACY_USE_ONLY
            "SHA224" -> null
            // We actively skip SHA-224 support.
            "SHA256" -> SHA256
            "SHA384" -> SHA384
            "SHA512" -> SHA512
            "SHA512_256" -> SHA512_256
            else -> error("Unsupported digest algorithm: $name")
        }
    }

    /**
     * Returns the value of an attribute that is encoded as a sequence of an
     * even number of hex digits, or as a double-quoted UTF-8 string. The
     * empty (zero-length) value is represented as "".
     */
    public open fun consumeBytes(key: String): Vec<UByte, Global> = (this.consumeOptionalBytes(key) ?: error("No attribute named \"$key\""))

    /**
     * Like `consumeBytes()` except it returns `None` if the test case
     * doesn't have the attribute.
     */
    public open fun consumeOptionalBytes(key: String): Vec<UByte, Global>? {
        val s = (this.consumeOptionalString(key) ?: return null)
        val result =
            run {
                val matchVal1 = s.asBytes()
                if (matchVal1.size >= 1 && matchVal1[0] == 34u.toUByte()) {
                    val s2 = matchVal1.subList(1, matchVal1.size)
                    // The value is a quoted UTF-8 string.
                    val s3 = ArrayDeque(s2)
                    val bytes = Vec.withCapacity<UByte>(s3.size.toUsize() - 1u, PrimitiveLayouts.U8)
                    while (true) {
                        val b1 =
                            run {
                                val matchVal2 = s3.removeFirstOrNull()
                                when {
                                    matchVal2 != null && matchVal2 == 92u.toUByte() -> {
                                        when (s3.removeFirstOrNull()) {
                                            // We don't allow all octal escape sequences, only "\0" for null.
                                            48u.toUByte() -> 0u.toUByte()
                                            116u.toUByte() -> 9u.toUByte()
                                            110u.toUByte() -> 10u.toUByte()
                                            // "\xHH"
                                            120u.toUByte() -> {
                                                val hi = (s3.removeFirstOrNull() ?: error("Invalid hex escape sequence in string."))
                                                val lo = (s3.removeFirstOrNull() ?: error("Invalid hex escape sequence in string."))
                                                run {
                                                    val matchVal4 = Pair(fromHexDigit(hi), fromHexDigit(lo))
                                                    if (matchVal4.first is Result.Ok && matchVal4.second is Result.Ok) {
                                                        val hi1 = matchVal4.first.okValue()
                                                        val lo1 = matchVal4.second.okValue()
                                                        (hi1.toUInt() shl 4).toUByte() or lo1
                                                    } else {
                                                        error("Invalid hex escape sequence in string.")
                                                    }
                                                }
                                            }
                                            else -> {
                                                error("Invalid hex escape sequence in string.")
                                            }
                                        }
                                    }
                                    matchVal2 != null && matchVal2 == 34u.toUByte() -> {
                                        if (s3.removeFirstOrNull() != null) {
                                            error("characters after the closing quote of a quoted string.")
                                        }
                                        break
                                    }
                                    matchVal2 != null -> {
                                        val b = matchVal2
                                        b
                                    }
                                    else -> error("Missing terminating '\"' in string literal.")
                                }
                            }
                        bytes.push(b1)
                    }
                    bytes
                } else {
                    // The value is hex encoded.
                    run {
                        val matchVal = fromHex(s.asStr())
                        when (matchVal) {
                            is Result.Ok<*, *> -> {
                                val s1 = matchVal.okValue()
                                s1
                            }
                            is Result.Err<*, *> -> {
                                val errStr = matchVal.errValue()
                                error("$errStr in $s")
                            }
                        }
                    }
                }
            }
        return result
    }

    /**
     * Returns the value of an attribute that is an integer, in decimal
     * notation.
     */
    public open fun consumeUsize(key: String): Usize {
        val s = this.consumeString(key)
        return rustFromStrRadixUsize(s.asStr(), 10u).unwrap()
    }

    /**
     * Returns the value of an attribute that is an integer, in decimal
     * notation, as a bit length.
     */
    public open fun consumeUsizeBits(key: String): BitLength<Usize> {
        val s = this.consumeString(key)
        val bits = rustFromStrRadixUsize(s.asStr(), 10u).unwrap()
        return BitLength.fromBits(bits)
    }

    /**
     * Returns the raw value of an attribute, without any unquoting or
     * other interpretation.
     */
    public open fun consumeString(key: String): RustAllocString = (this.consumeOptionalString(key) ?: error("No attribute named \"$key\""))

    /**
     * Like `consumeString()` except it returns `None` if the test case
     * doesn't have the attribute.
     */
    public open fun consumeOptionalString(key: String): RustAllocString? {
        for (writtenAt in 0u.toUsize() until this.attributes.len()) {
            val (name, value, _) = this.attributes.get(writtenAt)
            if (key == name.asStr()) {
                if (this.attributes.get(writtenAt).third) {
                    error("Attribute $key was already consumed")
                }
                this.attributes.set(writtenAt, this.attributes.get(writtenAt).copy(third = true))
                return value.clone()
            }
        }
        return null
    }

    public companion object {
        public operator fun invoke(
            attributes: Vec<Triple<RustAllocString, RustAllocString, Boolean>, Global>,
        ): TestCase =
            TestCase(
                attributesCtorArg = attributes,
            )
    }
}

/**
 * A test input file.
 */
public open class File(
    /**
     * The name (path) of the file.
     */
    public var fileName: String,
    /**
     * The contents of the file.
     */
    public var contents: String,
) {
    public companion object
}

/**
 * Parses test cases out of the given file, calling `f` on each vector until
 * `f` fails or until all the test vectors have been read. `f` can indicate
 * failure either by returning `Err()` or by panicking.
 */
public fun run(testFile: File, f: (String, TestCase) -> Result<Unit, Unspecified>) {
    val lines = testFile.contents.lines().iterator()
    val currentSection = RustAllocString.from("")
    var failed = false
    while (true) {
        val matchVal = parseTestCase(currentSection, lines)
        if (matchVal == null) break
        val testCase = matchVal
        val result =
            run {
                val matchVal1 = f(currentSection.asStr(), testCase)
                when {
                    matchVal1 is Result.Ok -> {
                        if (!testCase.attributes.any({ (_, _, consumed) -> !consumed })) {
                            Result.Ok<Unit, String>(Unit)
                        } else {
                            failed = true
                            Result.Err<Unit, String>("Test didn't consume all attributes.")
                        }
                    }
                    matchVal1 is Result.Err && matchVal1.errValue() == Unspecified() -> Result.Err("Test returned Err(error::Unspecified).")
                    else -> error("unreachable")
                }
            }
        if (result.isErr()) {
            failed = true
        }
        if (result is Result.Err) {
            val msg = result.errValue()
            println("${testFile.fileName}: $msg")
            for ((name, value, consumed) in testCase.attributes) {
                val consumedStr =
                    if (consumed) {
                        ""
                    } else {
                        " (unconsumed)"
                    }
                println("$name$consumedStr = $value")
            }
        }
    }
    if (failed) {
        error("Test failed.")
    }
}

/**
 * Decode an string of hex digits into a sequence of bytes. The input must
 * have an even number of digits.
 */
public fun fromHex(hexStr: String): Result<Vec<UByte, Global>, RustAllocString> {
    if (hexStr.length.toUsize() % 2u != 0u.toUsize()) {
        return Result.Err<Vec<UByte, Global>, RustAllocString>(RustAllocString.from("Hex string does not have an even number of digits"))
    }
    val result = Vec.withCapacity<UByte>(hexStr.length.toUsize() / 2u, PrimitiveLayouts.U8)
    for (digits in hexStr.encodeToByteArray().map { it.toUByte() }.chunks(2u.toUsize())) {
        val hi =
            when (val tryResult = fromHexDigit(digits[0])) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Vec<UByte, Global>, RustAllocString>(tryResult.errValue())
            }
        val lo =
            when (val tryResult = fromHexDigit(digits[1])) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Vec<UByte, Global>, RustAllocString>(tryResult.errValue())
            }
        result.push((hi * 0x10u.toUByte()).toUByte() or lo)
    }
    return Result.Ok<Vec<UByte, Global>, RustAllocString>(result)
}

internal fun fromHexDigit(d: UByte): Result<UByte, RustAllocString> {
    val DECIMAL: Pair<UByte, RangeInclusive<UByte>> = Pair(0u.toUByte(), RangeInclusive(48u.toUByte(), 57u.toUByte(), false))
    val HEX_LOWER: Pair<UByte, RangeInclusive<UByte>> = Pair(10u.toUByte(), RangeInclusive(97u.toUByte(), 102u.toUByte(), false))
    val HEX_UPPER: Pair<UByte, RangeInclusive<UByte>> = Pair(10u.toUByte(), RangeInclusive(65u.toUByte(), 70u.toUByte(), false))
    for ((offset, range) in listOf(DECIMAL, HEX_LOWER, HEX_UPPER)) {
        if (range.contains(d)) {
            return Result.Ok<UByte, RustAllocString>(((d - range.start()).toUByte() + offset).toUByte())
        }
    }
    return Result.Err<UByte, RustAllocString>(RustAllocString.from("Invalid hex digit '${d.toInt().toChar()}'"))
}

internal fun parseTestCase(currentSection: RustAllocString, lines: Iterator<String>): TestCase? {
    val attributes = Vec.new<Triple<RustAllocString, RustAllocString, Boolean>>(NativeHandleTypeLayout<Triple<RustAllocString, RustAllocString, Boolean>>())
    var isFirstLine = true
    while (true) {
        val line = if (lines.hasNext()) lines.next() else null
        if (line != null) {
            val text = line
            println("Line: $text")
        }
        when {
            // If we get to EOF when we're not in the middle of a test case,
            // then we're done.
            line == null && isFirstLine -> {
                return null
            }
            // End of the file on a non-empty test cases ends the test case.
            line == null -> {
                return TestCase(attributes = attributes)
            }
            // A blank line ends a test case if the test case isn't empty.
            line == "" -> {
                if (!isFirstLine) {
                    return TestCase(attributes = attributes)
                }
                // Ignore leading blank lines.
            }
            // Comments start with '#'; ignore them.
            line.startsWith('#') -> Unit
            line.startsWith('[') -> {
                val line1 = line
                check(isFirstLine)
                check(line1.endsWith(']'))
                currentSection.truncate(0u.toUsize())
                currentSection.pushStr(line1)
                currentSection.pop()
                currentSection.remove(0u.toUsize())
            }
            else -> {
                val line2 = line
                isFirstLine = false
                val parts: Vec<String, Global> = Vec.from(line2.split(" = ", limit = 2).toList(), NativeHandleTypeLayout<String>())
                if (parts.len() != 2u.toUsize()) {
                    error("Syntax error: Expected Key = Value.")
                }
                val key = parts.get(0u.toUsize()).trim()
                val value = parts.get(1u.toUsize()).trim()
                // Don't allow the value to be omitted. An empty value can be
                // represented as an empty quoted string.
                check(value.length.toUsize() != 0u.toUsize())
                // Checking isNone() ensures we don't accept duplicate keys.
                attributes.push(Triple(RustAllocString.from(key), RustAllocString.from(value), false))
            }
        }
    }
}

/**
 * An implementation of `SecureRandom` that always fills the output slice
 * with the given byte.
 */
public open class FixedByteRandom(
    public var byte: UByte,
) : SecureRandom {
    override fun toString(): String = "FixedByteRandom { byte: $byte }"

    public override fun fillImpl(dest: MutableList<UByte>): Result<Unit, Unspecified> {
        dest.fill(this.byte)
        return Result.Ok<Unit, Unspecified>(Unit)
    }

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<FixedByteRandom> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "FixedByteRandom",
                    fields =
                        listOf(
                            FieldSpec("byte", 1L, 1L),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    FixedByteRandom(
                        (PrimitiveLayouts.U8).readNative(addr),
                    )
                },
                { addr, value ->
                    (PrimitiveLayouts.U8).writeNative(addr, value.byte)
                },
            )

        public fun typeLayout(): StructTypeLayout<FixedByteRandom> = TYPE_LAYOUT
    }
}

/**
 * An implementation of `SecureRandom` that always fills the output slice
 * with the slice in `bytes`. The length of the slice given to `slice`
 * must match exactly.
 */
public open class FixedSliceRandom(
    public var bytes: List<UByte>,
) : SecureRandom {
    override fun toString(): String = "FixedSliceRandom { bytes: $bytes }"

    public override fun fillImpl(dest: MutableList<UByte>): Result<Unit, Unspecified> {
        run {
            val srcTmp0 = this.bytes
            check(srcTmp0.size == dest.size) { "source slice length (${srcTmp0.size}) does not match destination slice length (${dest.size})" }
            for (idxTmp0 in srcTmp0.indices) dest[idxTmp0] = srcTmp0[idxTmp0]
        }
        return Result.Ok<Unit, Unspecified>(Unit)
    }

    public companion object
}

/**
 * An implementation of `SecureRandom` where each slice in `bytes` is a
 * test vector for one call to `fill()`. *Not thread-safe.*
 *
 * The first slice in `bytes` is the output for the first call to
 * `fill()`, the second slice is the output for the second call to
 * `fill()`, etc. The output slice passed to `fill()` must have exactly
 * the length of the corresponding entry in `bytes`. `current` must be
 * initialized to zero. `fill()` must be called exactly once for each
 * entry in `bytes`.
 */
public open class FixedSliceSequenceRandom internal constructor(
    /**
     * The value.
     */
    public var bytes: List<List<UByte>>,
    currentCtorArg: AddressableLocal<Usize>,
) : SecureRandom,
    AutoCloseable {
    public var current: AddressableLocal<Usize> = currentCtorArg
        internal set

    override fun toString(): String = "FixedSliceSequenceRandom { bytes: $bytes, current: $current }"

    override fun close() {
        this.drop()
    }

    public override fun fillImpl(dest: MutableList<UByte>): Result<Unit, Unspecified> {
        val current = (PrimitiveLayouts.USIZE).readNative((this.current.asMutPtr()).rawAddress)
        val bytes = this.bytes[current]
        run {
            val srcTmp1 = bytes
            check(srcTmp1.size == dest.size) { "source slice length (${srcTmp1.size}) does not match destination slice length (${dest.size})" }
            for (idxTmp1 in srcTmp1.indices) dest[idxTmp1] = srcTmp1[idxTmp1]
        }
        // Remember that we returned this slice and prepare to return
        // the next one, if any.
        (this.current.asMutPtr()).let { targetPtr ->
            val targetLayout = PrimitiveLayouts.USIZE
            var currentValue = targetLayout.readNative(targetPtr.rawAddress)
            currentValue += (1u.toUsize())
            targetLayout.writeNative(targetPtr.rawAddress, currentValue)
        }
        return Result.Ok<Unit, Unspecified>(Unit)
    }

    public open fun drop() {
        // Ensure that `fill()` was called exactly the right number of
        // times.
        check((PrimitiveLayouts.USIZE).readNative((this.current.asMutPtr()).rawAddress) == this.bytes.size.toUsize())
    }

    public companion object {
        public operator fun invoke(
            bytes: List<List<UByte>>,
            current: AddressableLocal<Usize>,
        ): FixedSliceSequenceRandom =
            FixedSliceSequenceRandom(
                bytes = bytes,
                currentCtorArg = current,
            )
    }
}
