// port-lint: source polyfill/notsend.rs
package io.github.kotlinmania.ring.polyfill.notsend

import io.github.kotlinmania.ring.testutil.compileTimeAssertClone
import io.github.kotlinmania.ring.testutil.compileTimeAssertCopy
import io.github.kotlinmania.rustlang.core.marker.PhantomData
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.mem.sizeOf
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.toUsize

/**
 * A ZST that can be added to any type to make the type `!Send`.
 */
public open class NotSend internal constructor(
    valueCtorArg: PhantomData<MutPtr>,
) {
    public var value: PhantomData<MutPtr> = valueCtorArg
        internal set

    public var field0: PhantomData<MutPtr>
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): NotSend = NotSend(value)

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<NotSend> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "NotSend",
                    fields =
                        listOf(
                            FieldSpec("value", 0L, 1L),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    NotSend(
                        (PhantomData.typeLayout<MutPtr>()).readNative(addr),
                    )
                },
                { addr, value ->
                    (PhantomData.typeLayout<MutPtr>()).writeNative(addr, value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<NotSend> = TYPE_LAYOUT

        public operator fun invoke(
            value: PhantomData<MutPtr>,
        ): NotSend =
            NotSend(
                valueCtorArg = value,
            )

        public val VALUE: NotSend
            get() = NotSend(PhantomData())
    }
}

private val constCheckL27C6: Unit = compileTimeAssertClone<NotSend>()

private val constCheckL29C6: Unit = compileTimeAssertCopy<NotSend>()

private val constCheckL30C6: Unit = check(sizeOf<NotSend>(typeLayoutT = NotSend.typeLayout()) == 0u.toUsize())
