// port-lint: source ec/suite_b/ops/p256.rs
package io.github.kotlinmania.ring.ec.suiteb.ops.p256

import io.github.kotlinmania.ring.arithmetic.montgomery.Unencoded
import io.github.kotlinmania.ring.ec.suiteb.ops.PublicScalarOps
import io.github.kotlinmania.ring.ec.suiteb.ops.Q
import io.github.kotlinmania.ring.ec.suiteb.ops.elem.PublicElem
import io.github.kotlinmania.ring.ec.suiteb.ops.twinMulInefficient

public actual val PUBLIC_SCALAR_OPS: PublicScalarOps by lazy {
    PublicScalarOps(scalarOps = SCALAR_OPS, publicKeyOps = PUBLIC_KEY_OPS, twinMul = { gScalar, pScalar, pXy, cpu ->
        twinMulInefficient(PRIVATE_KEY_OPS, gScalar, pScalar, pXy, cpu)
    }, qMinusN = PublicElem.fromHex<Q, Unencoded>("4319055358e8617b0c46353d039cdaae"), scalarInvToMontVartime = { s, cpu -> PRIVATE_SCALAR_OPS.scalarInvToMont(s, cpu) })
}
