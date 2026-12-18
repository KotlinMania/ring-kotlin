// port-lint: source ec/suite_b/ops/p256.rs
package io.github.kotlinmania.ring.ec.suiteb.ops.p256

import io.github.kotlinmania.ring.arithmetic.montgomery.R
import io.github.kotlinmania.ring.arithmetic.montgomery.Unencoded
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.ec.suiteb.ops.Elem
import io.github.kotlinmania.ring.ec.suiteb.ops.Point
import io.github.kotlinmania.ring.ec.suiteb.ops.PublicScalarOps
import io.github.kotlinmania.ring.ec.suiteb.ops.Q
import io.github.kotlinmania.ring.ec.suiteb.ops.Scalar
import io.github.kotlinmania.ring.ec.suiteb.ops.elem.PublicElem
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.withStackFrame
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

internal fun twinMulNistz256(gScalar: Scalar<Unencoded>, pScalar: Scalar<Unencoded>, pXy: Pair<Elem<R>, Elem<R>>, cpu: Features): Point {
    val scaledG = pointMulBaseVartime(gScalar, cpu)
    val scaledP = PRIVATE_KEY_OPS.pointMul(pScalar, pXy, features())
    return PRIVATE_KEY_OPS.pointSum(scaledG, scaledP, cpu)
}

internal fun pointMulBaseVartime(gScalar: Scalar<Unencoded>, cpu: Features): Point {
    fun p256PointMulBaseVartime(r: MutPtr, gScalar1: ConstPtr) = pointMulBaseVartimeExternP256PointMulBaseVartime(r, gScalar1)
    val scaledG = Point.newAtInfinity()
    run {
        withStackFrame { callFrame ->
            val subSlice0 = callFrame.allocMutPtr(scaledG.xyz)
            val subSlice1 = callFrame.allocPtr(gScalar.limbs)
            try {
                p256PointMulBaseVartime(subSlice0, subSlice1)
            } finally {
                for (subIdx0 in scaledG.xyz.indices) scaledG.xyz[subIdx0] = PrimitiveLayouts.U64.readNative(subSlice0.rawAddress + subIdx0 * PrimitiveLayouts.U64.strideBytes)
            }
        }
    }
    return scaledG
}

public actual val PUBLIC_SCALAR_OPS: PublicScalarOps by lazy {
    PublicScalarOps(scalarOps = SCALAR_OPS, publicKeyOps = PUBLIC_KEY_OPS, twinMul = ::twinMulNistz256, qMinusN = PublicElem.fromHex<Q, Unencoded>("4319055358e8617b0c46353d039cdaae"), scalarInvToMontVartime = { s, cpu -> PRIVATE_SCALAR_OPS.scalarInvToMont(s, cpu) })
}

internal expect fun pointMulBaseVartimeExternP256PointMulBaseVartime(r: MutPtr, gScalar1: ConstPtr)
