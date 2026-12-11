// port-lint: tests ec/suite_b/ops/p256.rs
package io.github.kotlinmania.ring.ec.suiteb.ops.p256

import io.github.kotlinmania.ring.ec.suiteb.ops.PublicElem

public val GENERATOR: Pair<PublicElem<R>, PublicElem<R>> = Pair(PublicElem.fromHex("18905f76a53755c679fb732b7762251075ba95fc5fedb60179e730d418a9143c"), PublicElem.fromHex("8571ff1825885d85d2e88688dd21f3258b4ab8e4ba19e45cddf25357ce95560a"))
