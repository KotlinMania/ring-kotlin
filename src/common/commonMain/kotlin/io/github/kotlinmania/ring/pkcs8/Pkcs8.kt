// port-lint: source pkcs8.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.pkcs8

import io.github.kotlinmania.ring.ec.PKCS8_DOCUMENT_MAX_LEN
import io.github.kotlinmania.ring.error.keyrejected.KeyRejected
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.io.der.bitStringTaggedWithNoUnusedBits
import io.github.kotlinmania.ring.io.der.bitStringWithNoUnusedBits
import io.github.kotlinmania.ring.io.der.expectTagAndGetValue
import io.github.kotlinmania.ring.io.der.from
import io.github.kotlinmania.ring.io.der.nested
import io.github.kotlinmania.ring.io.der.smallNonnegativeInteger
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.convert.AsRef
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.ops.range.Range
import io.github.kotlinmania.rustlang.core.slice.splitAt
import io.github.kotlinmania.rustlang.core.toUsize
import io.github.kotlinmania.untrusted.input.Input
import io.github.kotlinmania.untrusted.reader.Reader
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

// PKCS#8 is specified in [RFC 5958].
//
// [RFC 5958]: https://tools.ietf.org/html/rfc5958

public open class PublicKeyOptions(
    /**
     * Should the wrong public key ASN.1 tagging used by early implementations
     * of PKCS#8 v2 (including earlier versions of *ring*) be accepted?
     */
    public var acceptLegacyEd25519PublicKeyTag: Boolean,
) {
    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<PublicKeyOptions> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "PublicKeyOptions",
                    fields =
                        listOf(
                            FieldSpec("acceptLegacyEd25519PublicKeyTag", 1L, 1L),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    PublicKeyOptions(
                        (PrimitiveLayouts.BOOL).readNative(addr),
                    )
                },
                { addr, value ->
                    (PrimitiveLayouts.BOOL).writeNative(addr, value.acceptLegacyEd25519PublicKeyTag)
                },
            )

        public fun typeLayout(): StructTypeLayout<PublicKeyOptions> = TYPE_LAYOUT
    }
}

public sealed class Version {
    public data object V1Only : Version()
    public data class V1OrV2(
        public var value: PublicKeyOptions,
    ) : Version()
    public data class V2Only(
        public var value: PublicKeyOptions,
    ) : Version()
}

/**
 * A template for constructing PKCS#8 documents.
 *
 * Note that this only works for ECC.
 */
public open class Template internal constructor(
    public var bytes: List<UByte>,
    algIdRangeCtorArg: Range<Usize>,
    // `bytes[algIdRange][curveIdIndex ..]` contains the OID identifying the,
    // curve, including the tag and length.
    public var curveIdIndex: Usize,
    // `bytes` will be split into two parts at `privateKeyIndex`, where the
    // first part is written before the private key and the second part is
    // written after the private key. The public key is written after the second
    // part.
    public var privateKeyIndex: Usize,
) {
    // The range within `bytes` that holds the value (not including the tag and
    // length) for use in the PKCS#8 document's privateKeyAlgorithm field.
    public var algIdRange: Range<Usize> = algIdRangeCtorArg
        internal set

    public open fun algIdValue(): Input = Input.from(this.algIdValue1())

    public open fun algIdValue1(): List<UByte> = ((this.bytes).subList(this.algIdRange.start.toIndex(), this.algIdRange.end.toIndex()))

    public open fun curveOid(): Input = Input.from(((this.algIdValue1()).subList(this.curveIdIndex.toIndex(), (this.algIdValue1()).size)))

    public companion object {
        public operator fun invoke(
            bytes: List<UByte>,
            algIdRange: Range<Usize>,
            curveIdIndex: Usize,
            privateKeyIndex: Usize,
        ): Template =
            Template(
                bytes = bytes,
                algIdRangeCtorArg = algIdRange,
                curveIdIndex = curveIdIndex,
                privateKeyIndex = privateKeyIndex,
            )
    }
}

/**
 * Parses an unencrypted PKCS#8 private key, verifies that it is the right type
 * of key, and returns the key value.
 *
 * PKCS#8 is specified in [RFC 5958].
 *
 * [RFC 5958]: https://tools.ietf.org/html/rfc5958
 */
public fun unwrapKey(template: Template, version: Version, input: Input): RustResult<Pair<Input, Input?>, KeyRejected> = unwrapKey(template.algIdValue(), version, input)

/**
 * Parses an unencrypted PKCS#8 private key, verifies that it is the right type
 * of key, and returns the key value.
 *
 * `algId` must be the encoded value (not including the outermost `SEQUENCE`
 * tag and length) of the `AlgorithmIdentifier` that identifies the key type.
 * The result will be an encoded `RSAPrivateKey` or `ECPrivateKey` or similar.
 *
 * PKCS#8 is specified in [RFC 5958].
 *
 * [RFC 5958]: https://tools.ietf.org/html/rfc5958
 */
public fun unwrapKey(algId: Input, version: Version, input: Input): RustResult<Pair<Input, Input?>, KeyRejected> =
    input.readAll(KeyRejected.invalidEncoding(), { input1 ->
        nested(input1, io.github.kotlinmania.ring.io.der.Tag.Sequence, KeyRejected.invalidEncoding(), { input2: Reader ->
            unwrapKeyInner(algId, version, input2)
        })
    })

internal fun unwrapKeyInner(algId: Input, version: Version, input: Reader): RustResult<Pair<Input, Input?>, KeyRejected> {
    val actualVersion =
        when (val tryResult = smallNonnegativeInteger(input).mapErr({ param0 -> KeyRejected.invalidEncoding() })) {
            is RustResult.Ok<*, *> -> tryResult.okValue()
            is RustResult.Err<*, *> -> return RustResult.Err<Pair<Input, Input?>, KeyRejected>(tryResult.errValue())
        }
    // Do things in a specific order to return more useful errors:
    // 1. Check for completely unsupported version.
    // 2. Check for algorithm mismatch.
    // 3. Check for algorithm-specific version mismatch.
    if (actualVersion > 1u.toUByte()) {
        return RustResult.Err<Pair<Input, Input?>, KeyRejected>(KeyRejected.versionNotSupported())
    }
    val actualAlgId =
        when (val tryResult = expectTagAndGetValue(input, io.github.kotlinmania.ring.io.der.Tag.Sequence).mapErr({ param0 -> KeyRejected.invalidEncoding() })) {
            is RustResult.Ok<*, *> -> tryResult.okValue()
            is RustResult.Err<*, *> -> return RustResult.Err<Pair<Input, Input?>, KeyRejected>(tryResult.errValue())
        }
    if (actualAlgId.asSliceLessSafe() != algId.asSliceLessSafe()) {
        return RustResult.Err<Pair<Input, Input?>, KeyRejected>(KeyRejected.wrongAlgorithm())
    }
    val publicKeyOptions =
        run {
            val matchVal = Pair(actualVersion, version)
            when {
                matchVal.first == 0u.toUByte() && matchVal.second == Version.V1Only -> null
                matchVal.first == 0u.toUByte() && matchVal.second is Version.V1OrV2 -> null
                matchVal.first == 1u.toUByte() && matchVal.second is Version.V1OrV2 -> {
                    val (options) = matchVal.second as Version.V1OrV2
                    options
                }
                matchVal.first == 1u.toUByte() && matchVal.second is Version.V2Only -> {
                    val (options1) = matchVal.second as Version.V2Only
                    options1
                }
                else -> {
                    return RustResult.Err<Pair<Input, Input?>, KeyRejected>(KeyRejected.versionNotSupported())
                }
            }
        }
    val privateKey =
        when (val tryResult = expectTagAndGetValue(input, io.github.kotlinmania.ring.io.der.Tag.OctetString).mapErr({ param0 -> KeyRejected.invalidEncoding() })) {
            is RustResult.Ok<*, *> -> tryResult.okValue()
            is RustResult.Err<*, *> -> return RustResult.Err<Pair<Input, Input?>, KeyRejected>(tryResult.errValue())
        }
    // Ignore any attributes that are present.
    if (input.peek(UByte.from(io.github.kotlinmania.ring.io.der.Tag.ContextSpecificConstructed0))) {
        when (val tryResult = expectTagAndGetValue(input, io.github.kotlinmania.ring.io.der.Tag.ContextSpecificConstructed0).mapErr({ param0 -> KeyRejected.invalidEncoding() })) {
            is RustResult.Ok<*, *> -> tryResult.okValue()
            is RustResult.Err<*, *> -> return RustResult.Err<Pair<Input, Input?>, KeyRejected>(tryResult.errValue())
        }
    }
    val publicKey1 =
        if (publicKeyOptions != null) {
            val options2 = publicKeyOptions
            val INCORRECT_LEGACY: io.github.kotlinmania.ring.io.der.Tag = io.github.kotlinmania.ring.io.der.Tag.ContextSpecificConstructed1
            if (input.atEnd()) {
                return RustResult.Err<Pair<Input, Input?>, KeyRejected>(KeyRejected.publicKeyIsMissing())
            }
            val result =
                if (options2.acceptLegacyEd25519PublicKeyTag && input.peek(UByte.from(INCORRECT_LEGACY))) {
                    nested(input, INCORRECT_LEGACY, Unspecified(), ::bitStringWithNoUnusedBits)
                } else {
                    bitStringTaggedWithNoUnusedBits(io.github.kotlinmania.ring.io.der.Tag.ContextSpecific1, input)
                }
            val publicKey =
                when (val tryResult = result.mapErr({ param0 -> KeyRejected.invalidEncoding() })) {
                    is RustResult.Ok<*, *> -> tryResult.okValue()
                    is RustResult.Err<*, *> -> return RustResult.Err<Pair<Input, Input?>, KeyRejected>(tryResult.errValue())
                }
            publicKey
        } else {
            null
        }
    return RustResult.Ok<Pair<Input, Input?>, KeyRejected>(Pair(privateKey, publicKey1))
}

/**
 * A generated PKCS#8 document.
 */
public open class Document(
    public var bytes: UByteArray,
    public var len: Usize,
) : AsRef<List<UByte>> {
    public override fun asRef(): List<UByte> = ((this.bytes).sliceArray(0 until this.len.toIndex())).asList()

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Document> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Document",
                    fields =
                        listOf(
                            FieldSpec("bytes", ((PKCS8_DOCUMENT_MAX_LEN).toLong() * (PrimitiveLayouts.U8).strideBytes), 1L),
                            FieldSpec("len", PrimitiveLayouts.USIZE.sizeBytes, PrimitiveLayouts.USIZE.alignBytes),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    Document(
                        (PrimitiveArrayLayouts.uByteArray(PKCS8_DOCUMENT_MAX_LEN.toIndex())).readNative(addr),
                        (PrimitiveLayouts.USIZE).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("len")),
                    )
                },
                { addr, value ->
                    (PrimitiveArrayLayouts.uByteArray(PKCS8_DOCUMENT_MAX_LEN.toIndex())).writeNative(addr, value.bytes)
                    (PrimitiveLayouts.USIZE).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("len"), value.len)
                },
            )

        public fun typeLayout(): StructTypeLayout<Document> = TYPE_LAYOUT
    }
}

public fun wrapKey(template: Template, privateKey: List<UByte>, publicKey: List<UByte>): Document {
    val result = Document(bytes = UByteArray(PKCS8_DOCUMENT_MAX_LEN.toIndex()) { 0u.toUByte() }, len = template.bytes.size.toUsize() + privateKey.size.toUsize() + publicKey.size.toUsize())
    run {
        val subSlice3 = result.bytes.slice(0 until result.len.toIndex()).toMutableList()
        try {
            wrapKeyInner(template, privateKey, publicKey, subSlice3)
        } finally {
            for (subIdx3 in subSlice3.indices) result.bytes[subIdx3] = subSlice3[subIdx3]
        }
    }
    return result
}

/**
 * Formats a private key "prefix||privateKey||middle||publicKey" where
 * `template` is "prefix||middle" split at position `privateKeyIndex`.
 */
internal fun wrapKeyInner(template: Template, privateKey: List<UByte>, publicKey: List<UByte>, bytes: MutableList<UByte>) {
    val (beforePrivateKey, afterPrivateKey) = template.bytes.splitAt(template.privateKeyIndex)
    val privateKeyEndIndex = template.privateKeyIndex + privateKey.size.toUsize()
    run {
        val copyLen0 = bytes.size
        val copyEnd0 = template.privateKeyIndex.toIndex()
        val srcTmp0 = beforePrivateKey
        check(0 in 0..copyEnd0 && copyEnd0 <= copyLen0 && srcTmp0.size == copyEnd0 - 0) { "source slice length (${srcTmp0.size}) does not match destination slice length (${copyEnd0 - 0})" }
        for (idxTmp0 in srcTmp0.indices) bytes[idxTmp0] = srcTmp0[idxTmp0]
    }
    run {
        val copyStart1 = template.privateKeyIndex.toIndex()
        val copyLen1 = bytes.size
        val copyEnd1 = privateKeyEndIndex.toIndex()
        val srcTmp1 = privateKey
        check(copyStart1 in 0..copyEnd1 && copyEnd1 <= copyLen1 && srcTmp1.size == copyEnd1 - copyStart1) { "source slice length (${srcTmp1.size}) does not match destination slice length (${copyEnd1 - copyStart1})" }
        for (idxTmp1 in srcTmp1.indices) bytes[(copyStart1) + idxTmp1] = srcTmp1[idxTmp1]
    }
    run {
        val copyStart2 = privateKeyEndIndex.toIndex()
        val copyLen2 = bytes.size
        val copyEnd2 = (privateKeyEndIndex + afterPrivateKey.size.toUsize()).toIndex()
        val srcTmp2 = afterPrivateKey
        check(copyStart2 in 0..copyEnd2 && copyEnd2 <= copyLen2 && srcTmp2.size == copyEnd2 - copyStart2) { "source slice length (${srcTmp2.size}) does not match destination slice length (${copyEnd2 - copyStart2})" }
        for (idxTmp2 in srcTmp2.indices) bytes[(copyStart2) + idxTmp2] = srcTmp2[idxTmp2]
    }
    run {
        val copyStart3 = (privateKeyEndIndex + afterPrivateKey.size.toUsize()).toIndex()
        val copyLen3 = bytes.size
        val srcTmp3 = publicKey
        check(copyStart3 in 0..copyLen3 && srcTmp3.size == copyLen3 - copyStart3) { "source slice length (${srcTmp3.size}) does not match destination slice length (${copyLen3 - copyStart3})" }
        for (idxTmp3 in srcTmp3.indices) bytes[(copyStart3) + idxTmp3] = srcTmp3[idxTmp3]
    }
}
