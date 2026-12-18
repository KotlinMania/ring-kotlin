// port-lint: source aead/chacha20_poly1305_openssh.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.chacha20poly1305openssh

import io.github.kotlinmania.ring.aead.Aad
import io.github.kotlinmania.ring.aead.TAG_LEN
import io.github.kotlinmania.ring.aead.chacha.Counter
import io.github.kotlinmania.ring.aead.chacha.KEY_LEN
import io.github.kotlinmania.ring.aead.chacha.Overlapping
import io.github.kotlinmania.ring.aead.chacha20poly1305.begin
import io.github.kotlinmania.ring.aead.nonce.Nonce
import io.github.kotlinmania.ring.aead.poly1305.sign
import io.github.kotlinmania.ring.bb.verifySlicesAreEqual
import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.error.erase
import io.github.kotlinmania.ring.error.inputtoolong.InputTooLongError
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.polyfill.slice.splitFirstChunkMut
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.chunksExactMut
import io.github.kotlinmania.rustlang.core.slice.splitAt
import io.github.kotlinmania.rustlang.core.toUsize

// The [chacha20-poly1305@openssh.com] AEAD-ish construct.
//
// This should only be used by SSH implementations. It has a similar, but
// different API from `ring.aead` because the construct cannot use the same
// API as `ring.aead` due to the way the construct handles the encrypted
// packet length.
//
// The concatenation of a and b is denoted `a || b`. `K_1` and `K_2` are defined
// in the [chacha20-poly1305@openssh.com] specification. `packetLength`,
// `paddingLength`, `payload`, and `random padding` are defined in
// [RFC 4253]. The term `plaintext` is used as a shorthand for
// `paddingLength || payload || random padding`.
//
// [chacha20-poly1305@openssh.com]:
//    http://cvsweb.openbsd.org/cgi-bin/cvsweb/src/usr.bin/ssh/PROTOCOL.chacha20poly1305?annotate=HEAD
// [RFC 4253]: https://tools.ietf.org/html/rfc4253

/**
 * A key for sealing packets.
 */
public open class SealingKey(
    public var key: Key,
) {
    /**
     * Seals (encrypts and signs) a packet.
     *
     * On input, `plaintextInCiphertextOut` must contain the unencrypted
     * `packetLength || plaintext` where `plaintext` is the
     * `paddingLength || payload || random padding`. It will be overwritten by
     * `encryptedPacketLength || ciphertext`, where `encryptedPacketLength`
     * is encrypted with `K_1` and `ciphertext` is encrypted by `K_2`.
     *
     * # Panics
     *
     * Panics if `plaintextInCiphertextOut.len()<PACKET_LENGTH_LEN`.
     *
     * Panics if `plaintextInCiphertextOut` is longer than the maximum
     * input size for ChaCha20-Poly1305. Note that this limit is much,
     * much larger than SSH's 256KB maximum record size.
     */
    public open fun sealInPlace(sequenceNumber: UInt, plaintextInCiphertextOut: MutableList<UByte>, tagOut: UByteArray) {
        val tagOut1 = tagOut
        // Note/Note(SemVer): Refactor API to return an error.
        val (lenInOut: MutableList<UByte>, dataAndPaddingInOut) = splitFirstChunkMut(plaintextInCiphertextOut, PACKET_LENGTH_LEN)!!
        val cpu = features()
        // Note/Note(SemVer): Refactor API to return an error.
        val (counter, polyKey) = begin(this.key.k2, makeNonce(sequenceNumber), Aad.from(lenInOut), dataAndPaddingInOut, cpu).mapErr({ erase<InputTooLongError<Usize>>(it) }).unwrap()
        run<Counter> {
            run {
                val subSlice1 = lenInOut.toUByteArray()
                try {
                    this.key.k1.encryptSingleBlockWithCtr0(makeNonce(sequenceNumber), subSlice1, cpu, PACKET_LENGTH_LEN)
                } finally {
                    for (subIdx1 in subSlice1.indices) lenInOut[subIdx1] = subSlice1[subIdx1]
                }
            }
        }
        this.key.k2.encrypt(counter, Overlapping.from(dataAndPaddingInOut), cpu)
        val tupleStructVal = sign(polyKey, plaintextInCiphertextOut, cpu)
        val tag = tupleStructVal.value
        (tag).copyInto(tagOut1)
    }

    public companion object {
        /**
         * Constructs a new `SealingKey`.
         */
        public fun new(keyMaterial: UByteArray): SealingKey = SealingKey(key = Key.new(keyMaterial))
    }
}

/**
 * A key for opening packets.
 */
public open class OpeningKey(
    public var key: Key,
) {
    /**
     * Returns the decrypted, but unauthenticated, packet length.
     *
     * Importantly, the result won't be authenticated until `openInPlace` is
     * called.
     */
    public open fun decryptPacketLength(sequenceNumber: UInt, encryptedPacketLength: UByteArray): UByteArray {
        val cpu = features()
        val packetLength = encryptedPacketLength.copyOf()
        run<Counter> { this.key.k1.encryptSingleBlockWithCtr0(makeNonce(sequenceNumber), packetLength, cpu, PACKET_LENGTH_LEN) }
        return packetLength
    }

    /**
     * Opens (authenticates and decrypts) a packet.
     *
     * `ciphertextInPlaintextOut` must be of the form
     * `encryptedPacketLength || ciphertext` where `ciphertext` is the
     * encrypted `plaintext`. When the function succeeds the ciphertext is
     * replaced by the plaintext and the result is `Ok(plaintext)`, where
     * `plaintext` is `ciphertextInPlaintextOut[PACKET_LENGTH_LEN ..]`;
     * otherwise the contents of `ciphertextInPlaintextOut` are unspecified
     * and must not be used.
     */
    public open fun openInPlace(sequenceNumber: UInt, ciphertextInPlaintextOut: MutableList<UByte>, tag: UByteArray): Result<List<UByte>, Unspecified> {
        val (packetLength: MutableList<UByte>, afterPacketLength) =
            when (val tryResult = (splitFirstChunkMut(ciphertextInPlaintextOut, PACKET_LENGTH_LEN)?.let { Result.Ok<Pair<MutableList<UByte>, MutableList<UByte>>, Unspecified>(it) } ?: Result.Err<Pair<MutableList<UByte>, MutableList<UByte>>, Unspecified>(Unspecified()))) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<List<UByte>, Unspecified>(tryResult.errValue())
            }
        val cpu = features()
        val (counter, polyKey) =
            when (val tryResult = begin(this.key.k2, makeNonce(sequenceNumber), Aad.from(packetLength), afterPacketLength, cpu).mapErr({ erase<InputTooLongError<Usize>>(it) })) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<List<UByte>, Unspecified>(tryResult.errValue())
            }
        // We must verify the tag before decrypting so that
        // `ciphertextInPlaintextOut` is unmodified if verification fails.
        // This is beyond what we guarantee.
        val calculatedTag = sign(polyKey, ciphertextInPlaintextOut, cpu)
        when (val tryResult = verifySlicesAreEqual(calculatedTag.asRef(), tag.asList())) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<List<UByte>, Unspecified>(tryResult.errValue())
        }
        // Won't panic because the length was checked above.
        val afterPacketLength1 = ciphertextInPlaintextOut.subList(PACKET_LENGTH_LEN.toIndex(), ciphertextInPlaintextOut.size)
        this.key.k2.encrypt(counter, Overlapping.from(afterPacketLength1), cpu)
        return Result.Ok<List<UByte>, Unspecified>(afterPacketLength1)
    }

    public companion object {
        /**
         * Constructs a new `OpeningKey`.
         */
        public fun new(keyMaterial: UByteArray): OpeningKey = OpeningKey(key = Key.new(keyMaterial))
    }
}

public open class Key(
    public var k1: io.github.kotlinmania.ring.aead.chacha.Key,
    public var k2: io.github.kotlinmania.ring.aead.chacha.Key,
) {
    public companion object {
        public fun new(keyMaterial: UByteArray): Key {
            // The first half becomes K_2 and the second half becomes K_1.
            val (k2, k1) = keyMaterial.chunksExactMut((keyMaterial.size + 1).toUsize()).intoRemainder().splitAt(KEY_LEN)
            return Key(
                k1 =
                    io.github.kotlinmania.ring.aead.chacha.Key.new(
                        run {
                            val slice = k1
                            check(slice.size == KEY_LEN.toIndex())
                            slice.toUByteArray()
                        },
                    ),
                k2 =
                    io.github.kotlinmania.ring.aead.chacha.Key.new(
                        run {
                            val slice = k2
                            check(slice.size == KEY_LEN.toIndex())
                            slice.toUByteArray()
                        },
                    ),
            )
        }
    }
}

internal fun makeNonce(sequenceNumber: UInt): Nonce {
    val sliceVal =
        run {
            val rawBits = sequenceNumber
            ubyteArrayOf((rawBits shr 24).toUByte(), (rawBits shr 16).toUByte(), (rawBits shr 8).toUByte(), rawBits.toUByte())
        }
    val s0 = sliceVal[0]
    val s1 = sliceVal[1]
    val s2 = sliceVal[2]
    val s3 = sliceVal[3]
    val nonce = ubyteArrayOf(0u.toUByte(), 0u.toUByte(), 0u.toUByte(), 0u.toUByte(), 0u.toUByte(), 0u.toUByte(), 0u.toUByte(), 0u.toUByte(), s0, s1, s2, s3)
    return Nonce.assumeUniqueForKey(nonce)
}

/**
 * The length of key.
 */
public val KEY_LEN: Usize = KEY_LEN * 2u

/**
 * The length in bytes of the `packetLength` field in a SSH packet.
 */
public val PACKET_LENGTH_LEN: Usize = 4u.toUsize()

// 32 bits

/**
 * The length in bytes of an authentication tag.
 */
public val TAG_LEN: Usize
    get() = TAG_LEN
