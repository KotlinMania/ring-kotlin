// port-lint: source aead/chacha20_poly1305/integrated.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.chacha20poly1305.integrated

import io.github.kotlinmania.ring.aead.Aad
import io.github.kotlinmania.ring.aead.TAG_LEN
import io.github.kotlinmania.ring.aead.Tag
import io.github.kotlinmania.ring.aead.asRef
import io.github.kotlinmania.ring.aead.chacha.Overlapping
import io.github.kotlinmania.ring.aead.chacha20poly1305.KEY_LEN
import io.github.kotlinmania.ring.aead.chacha20poly1305.Key
import io.github.kotlinmania.ring.aead.chacha20poly1305.checkInputLengths
import io.github.kotlinmania.ring.aead.nonce.NONCE_LEN
import io.github.kotlinmania.ring.aead.nonce.Nonce
import io.github.kotlinmania.ring.cpu.intel.Avx2
import io.github.kotlinmania.ring.cpu.intel.Bmi2
import io.github.kotlinmania.ring.cpu.intel.Sse41
import io.github.kotlinmania.ring.error.inputtoolong.InputTooLongError
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.mem.AlignedTypeLayout
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TransparentTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.mem.alignUpBytes
import io.github.kotlinmania.rustlang.core.mem.allocateNativeCell
import io.github.kotlinmania.rustlang.core.mem.withStackFrame
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toUsize

public typealias RequiredCpuFeatures = Sse41

public typealias OptionalCpuFeatures = Pair<Avx2, Bmi2>

public fun seal(destructuredArg0: Key, nonce: Nonce, aad: Aad<List<UByte>>, inOut: MutableList<UByte>, requiredCpuFeatures: RequiredCpuFeatures, optionalCpuFeatures: OptionalCpuFeatures?): Result<Tag, InputTooLongError<Usize>> {
    val key = destructuredArg0.value

    // Note: BoringSSL uses `alignas(16)` on `key` instead of on the
    // structure, but Rust can't do that yet; see
    // https://github.com/rust-lang/rust/issues/73557.
    //
    // Keep in sync with the anonymous struct of BoringSSL's
    // `chacha20Poly1305SealData`.
    open class SealDataIn(
        public var key: UIntArray,
        public var counter: UInt,
        public var nonce: UByteArray,
        public var extraCiphertext: ConstPtr,
        public var extraCiphertextLen: Usize,
    ) {
        public open fun clone(): SealDataIn = SealDataIn(this.key.copyOf(), counter, this.nonce.copyOf(), extraCiphertext, extraCiphertextLen)
    }
    fun localTypeLayoutL82C11(): StructTypeLayout<SealDataIn> {
        val structLayout =
            StructLayout.compute(
                name = "SealDataIn",
                fields =
                    listOf(
                        FieldSpec("key", ((KEY_LEN / 4u).toLong() * (PrimitiveLayouts.U32).strideBytes), 4L),
                        FieldSpec("counter", 4L, 4L),
                        FieldSpec("nonce", ((NONCE_LEN).toLong() * (PrimitiveLayouts.U8).strideBytes), 1L),
                        FieldSpec("extraCiphertext", 8L, 8L),
                        FieldSpec("extraCiphertextLen", PrimitiveLayouts.USIZE.sizeBytes, PrimitiveLayouts.USIZE.alignBytes),
                    ),
                repr = ReprKind.C,
                explicitAlign = 16L,
            )
        return StructTypeLayout(
            structLayout,
            { addr ->
                SealDataIn(
                    (PrimitiveArrayLayouts.uIntArray((KEY_LEN / 4u).toIndex())).readNative(addr),
                    (PrimitiveLayouts.U32).readNative(addr + structLayout.offsetOf("counter")),
                    (PrimitiveArrayLayouts.uByteArray(NONCE_LEN.toIndex())).readNative(addr + structLayout.offsetOf("nonce")),
                    (PrimitiveLayouts.constPtrLayout(64)).readNative(addr + structLayout.offsetOf("extraCiphertext")),
                    (PrimitiveLayouts.USIZE).readNative(addr + structLayout.offsetOf("extraCiphertextLen")),
                )
            },
            { addr, value ->
                (PrimitiveArrayLayouts.uIntArray((KEY_LEN / 4u).toIndex())).writeNative(addr, value.key)
                (PrimitiveLayouts.U32).writeNative(addr + structLayout.offsetOf("counter"), value.counter)
                (PrimitiveArrayLayouts.uByteArray(NONCE_LEN.toIndex())).writeNative(addr + structLayout.offsetOf("nonce"), value.nonce)
                (PrimitiveLayouts.constPtrLayout(64)).writeNative(addr + structLayout.offsetOf("extraCiphertext"), value.extraCiphertext)
                (PrimitiveLayouts.USIZE).writeNative(addr + structLayout.offsetOf("extraCiphertextLen"), value.extraCiphertextLen)
            },
        )
    }
    return withStackFrame { stackFrame ->
        when (val tryResult = checkInputLengths(aad, inOut)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Tag, InputTooLongError<Usize>>(tryResult.errValue())
        }
        val data = InOut(input = SealDataIn(key = key.wordsLessSafe().copyOf(), counter = 0u, nonce = nonce.asRef().copyOf(), extraCiphertext = ConstPtr(0L), extraCiphertextLen = 0u.toUsize()))
        // Encrypts `plaintextLen` bytes from `plaintext` and writes them to `outCiphertext`.
        val output = stackFrame.allocMutPtr(inOut)
        val input = stackFrame.allocPtr(inOut)
        val len = inOut.size.toUsize()
        val ad = stackFrame.allocPtr(aad.asRef())
        val adLen = aad.asRef().size.toUsize()
        val tag: UByteArray
        run<Sse41> { requiredCpuFeatures }
        if (
            when {
                optionalCpuFeatures != null -> true
                else -> false
            }
        ) {
            fun chacha20Poly1305SealAvx2(outCiphertext: MutPtr, plaintext: ConstPtr, plaintextLen: Usize, ad1: ConstPtr, adLen1: Usize, data1: InOut<SealDataIn>) = sealExternChacha20Poly1305SealAvx2(outCiphertext, plaintext, plaintextLen, ad1, adLen1, data1, localTypeLayoutL82C11())
            tag =
                run {
                    run {
                        val subSlice0 = output
                        try {
                            chacha20Poly1305SealAvx2(subSlice0, input, len, ad, adLen, data)
                        } finally {
                            for (subIdx0 in inOut.indices) inOut[subIdx0] = PrimitiveLayouts.U8.readNative(subSlice0.rawAddress + subIdx0 * PrimitiveLayouts.U8.strideBytes)
                        }
                    }
                    data.out!!.tag
                }
        } else {
            fun chacha20Poly1305SealSse41(outCiphertext: MutPtr, plaintext: ConstPtr, plaintextLen: Usize, ad1: ConstPtr, adLen1: Usize, data1: InOut<SealDataIn>) = sealExternChacha20Poly1305SealSse41(outCiphertext, plaintext, plaintextLen, ad1, adLen1, data1, localTypeLayoutL82C11())
            tag =
                run {
                    run {
                        val subSlice0 = output
                        try {
                            chacha20Poly1305SealSse41(subSlice0, input, len, ad, adLen, data)
                        } finally {
                            for (subIdx0 in inOut.indices) inOut[subIdx0] = PrimitiveLayouts.U8.readNative(subSlice0.rawAddress + subIdx0 * PrimitiveLayouts.U8.strideBytes)
                        }
                    }
                    data.out!!.tag
                }
        }
        Result.Ok<Tag, InputTooLongError<Usize>>(Tag(tag))
    }
}

public fun open(destructuredArg0: Key, nonce: Nonce, aad: Aad<List<UByte>>, inOut: Overlapping, requiredCpuFeatures: RequiredCpuFeatures, optionalCpuFeatures: OptionalCpuFeatures?): Result<Tag, InputTooLongError<Usize>> {
    val key = destructuredArg0.value

    // Note: BoringSSL uses `alignas(16)` on `key` instead of on the
    // structure, but Rust can't do that yet; see
    // https://github.com/rust-lang/rust/issues/73557.
    //
    // Keep in sync with the anonymous struct of BoringSSL's
    // `chacha20Poly1305OpenData`.
    open class OpenDataIn(
        public var key: UIntArray,
        public var counter: UInt,
        public var nonce: UByteArray,
    ) {
        public open fun clone(): OpenDataIn = OpenDataIn(this.key.copyOf(), counter, this.nonce.copyOf())
    }
    fun localTypeLayoutL159C11(): StructTypeLayout<OpenDataIn> {
        val structLayout =
            StructLayout.compute(
                name = "OpenDataIn",
                fields =
                    listOf(
                        FieldSpec("key", ((KEY_LEN / 4u).toLong() * (PrimitiveLayouts.U32).strideBytes), 4L),
                        FieldSpec("counter", 4L, 4L),
                        FieldSpec("nonce", ((NONCE_LEN).toLong() * (PrimitiveLayouts.U8).strideBytes), 1L),
                    ),
                repr = ReprKind.C,
                explicitAlign = 16L,
            )
        return StructTypeLayout(
            structLayout,
            { addr ->
                OpenDataIn(
                    (PrimitiveArrayLayouts.uIntArray((KEY_LEN / 4u).toIndex())).readNative(addr),
                    (PrimitiveLayouts.U32).readNative(addr + structLayout.offsetOf("counter")),
                    (PrimitiveArrayLayouts.uByteArray(NONCE_LEN.toIndex())).readNative(addr + structLayout.offsetOf("nonce")),
                )
            },
            { addr, value ->
                (PrimitiveArrayLayouts.uIntArray((KEY_LEN / 4u).toIndex())).writeNative(addr, value.key)
                (PrimitiveLayouts.U32).writeNative(addr + structLayout.offsetOf("counter"), value.counter)
                (PrimitiveArrayLayouts.uByteArray(NONCE_LEN.toIndex())).writeNative(addr + structLayout.offsetOf("nonce"), value.nonce)
            },
        )
    }
    when (val tryResult = checkInputLengths(aad, inOut.input())) {
        is Result.Ok<*, *> -> tryResult.okValue()
        is Result.Err<*, *> -> return Result.Err<Tag, InputTooLongError<Usize>>(tryResult.errValue())
    }
    val data = InOut(input = OpenDataIn(key = key.wordsLessSafe().copyOf(), counter = 0u, nonce = nonce.asRef().copyOf()))
    return inOut.withInputOutputLen({ input: ConstPtr, output: MutPtr, len: Usize ->
        withStackFrame { stackFrame1 ->
            val ad = stackFrame1.allocPtr(aad.asRef())
            val adLen = aad.asRef().size.toUsize()
            val tag: UByteArray
            run<Sse41> { requiredCpuFeatures }
            if (
                when {
                    optionalCpuFeatures != null -> true
                    else -> false
                }
            ) {
                fun chacha20Poly1305OpenAvx2(outPlaintext: MutPtr, ciphertext: ConstPtr, plaintextLen: Usize, ad1: ConstPtr, adLen1: Usize, data1: InOut<OpenDataIn>) = openExternChacha20Poly1305OpenAvx2(outPlaintext, ciphertext, plaintextLen, ad1, adLen1, data1, localTypeLayoutL159C11())
                tag =
                    run {
                        chacha20Poly1305OpenAvx2(output, input, len, ad, adLen, data)
                        data.out!!.tag
                    }
            } else {
                fun chacha20Poly1305OpenSse41(outPlaintext: MutPtr, ciphertext: ConstPtr, plaintextLen: Usize, ad1: ConstPtr, adLen1: Usize, data1: InOut<OpenDataIn>) = openExternChacha20Poly1305OpenSse41(outPlaintext, ciphertext, plaintextLen, ad1, adLen1, data1, localTypeLayoutL159C11())
                tag =
                    run {
                        chacha20Poly1305OpenSse41(output, input, len, ad, adLen, data)
                        data.out!!.tag
                    }
            }
            Result.Ok<Tag, InputTooLongError<Usize>>(Tag(tag))
        }
    })
}

// Keep in sync with BoringSSL's `chacha20Poly1305OpenData` and
// `chacha20Poly1305SealData`.
public open class InOut<T>(
    public var input: T? = null,
    public var out: Out? = null,
) {
    public companion object {
        public fun <T> typeLayout(typeLayoutT: TypeLayout<T>): TypeLayout<InOut<T>> =
            object : TypeLayout<InOut<T>> {
                override val alignBytes: Long = listOf((typeLayoutT).alignBytes, (Out.typeLayout()).alignBytes).max()
                override val sizeBytes: Long = alignUpBytes(listOf((typeLayoutT).sizeBytes, (Out.typeLayout()).sizeBytes).max(), alignBytes)
                override fun readNative(addr: Long): InOut<T> =
                    InOut<T>(input = (typeLayoutT).readNative(addr), out = Out(Out.typeLayout().readNative(addr).tag))
                override fun writeNative(addr: Long, value: InOut<T>) {
                    value.input?.let { (typeLayoutT).writeNative(addr, it) }
                    value.out?.let { (Out.typeLayout()).writeNative(addr, it) }
                }
            }
    }
}

// It isn't obvious whether the assembly code works for tags that aren't
// 16-byte aligned. In practice it will always be 16-byte aligned because it
// is embedded in a union where the other member of the union is 16-byte
// aligned.
public open class Out internal constructor(
    public val fieldStorage: MutPtr,
    public val fieldLayout: TypeLayout<UByteArray> = PrimitiveArrayLayouts.uByteArray(TAG_LEN.toIndex()),
) {
    public var tag: UByteArray
        get() = fieldLayout.readNative(fieldStorage.rawAddress)
        set(value) {
            fieldLayout.writeNative(fieldStorage.rawAddress, value)
        }

    internal constructor(tag: UByteArray, fieldLayout: TypeLayout<UByteArray> = PrimitiveArrayLayouts.uByteArray(TAG_LEN.toIndex())) : this(allocateNativeCell(tag, AlignedTypeLayout(fieldLayout, 16L)), AlignedTypeLayout(fieldLayout, 16L))

    public fun pointerLayout(): TypeLayout<Out> = TransparentTypeLayout(fieldLayout, { ptr, layout -> Out(ptr, layout) }, { it.tag })

    public open fun clone(): Out = Out(tag, fieldLayout)

    public companion object {
        public operator fun invoke(tag: UByteArray, fieldLayout: TypeLayout<UByteArray> = PrimitiveArrayLayouts.uByteArray(TAG_LEN.toIndex())): Out = Out(tag, fieldLayout)

        public fun fromFieldStorage(fieldStorage: MutPtr, fieldLayout: TypeLayout<UByteArray> = PrimitiveArrayLayouts.uByteArray(TAG_LEN.toIndex())): Out = Out(fieldStorage, fieldLayout)

        public fun typeLayout(): TypeLayout<Out> = TransparentTypeLayout(AlignedTypeLayout(PrimitiveArrayLayouts.uByteArray(TAG_LEN.toIndex()), 16L), { ptr, layout -> Out(ptr, layout) }, { it.tag })
    }
}

internal expect fun <SealDataIn> sealExternChacha20Poly1305SealAvx2(outCiphertext: MutPtr, plaintext: ConstPtr, plaintextLen: Usize, ad1: ConstPtr, adLen1: Usize, data1: InOut<SealDataIn>, typeLayoutSealDataIn: TypeLayout<SealDataIn>)

internal expect fun <SealDataIn> sealExternChacha20Poly1305SealSse41(outCiphertext: MutPtr, plaintext: ConstPtr, plaintextLen: Usize, ad1: ConstPtr, adLen1: Usize, data1: InOut<SealDataIn>, typeLayoutSealDataIn: TypeLayout<SealDataIn>)

internal expect fun <OpenDataIn> openExternChacha20Poly1305OpenAvx2(outPlaintext: MutPtr, ciphertext: ConstPtr, plaintextLen: Usize, ad1: ConstPtr, adLen1: Usize, data1: InOut<OpenDataIn>, typeLayoutOpenDataIn: TypeLayout<OpenDataIn>)

internal expect fun <OpenDataIn> openExternChacha20Poly1305OpenSse41(outPlaintext: MutPtr, ciphertext: ConstPtr, plaintextLen: Usize, ad1: ConstPtr, adLen1: Usize, data1: InOut<OpenDataIn>, typeLayoutOpenDataIn: TypeLayout<OpenDataIn>)
