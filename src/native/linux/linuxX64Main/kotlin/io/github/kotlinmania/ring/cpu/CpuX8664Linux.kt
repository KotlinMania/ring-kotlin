// port-lint: source cpu.rs
package io.github.kotlinmania.ring.cpu

import io.github.kotlinmania.ring.cpu.intel.Adx
import io.github.kotlinmania.ring.cpu.intel.Aes
import io.github.kotlinmania.ring.cpu.intel.Avx
import io.github.kotlinmania.ring.cpu.intel.Avx2
import io.github.kotlinmania.ring.cpu.intel.Bmi1
import io.github.kotlinmania.ring.cpu.intel.Bmi2
import io.github.kotlinmania.ring.cpu.intel.ClMul
import io.github.kotlinmania.ring.cpu.intel.IntelCpu
import io.github.kotlinmania.ring.cpu.intel.Movbe
import io.github.kotlinmania.ring.cpu.intel.Sha
import io.github.kotlinmania.ring.cpu.intel.Sse41
import io.github.kotlinmania.ring.cpu.intel.Ssse3
import io.github.kotlinmania.ring.cpu.intel.VAesClmul
import io.github.kotlinmania.ring.cpu.intel.getFeatureAdx
import io.github.kotlinmania.ring.cpu.intel.getFeatureAes
import io.github.kotlinmania.ring.cpu.intel.getFeatureAvx
import io.github.kotlinmania.ring.cpu.intel.getFeatureAvx2
import io.github.kotlinmania.ring.cpu.intel.getFeatureBmi1
import io.github.kotlinmania.ring.cpu.intel.getFeatureBmi2
import io.github.kotlinmania.ring.cpu.intel.getFeatureClMul
import io.github.kotlinmania.ring.cpu.intel.getFeatureIntelCpu
import io.github.kotlinmania.ring.cpu.intel.getFeatureMovbe
import io.github.kotlinmania.ring.cpu.intel.getFeatureSha
import io.github.kotlinmania.ring.cpu.intel.getFeatureSse41
import io.github.kotlinmania.ring.cpu.intel.getFeatureSsse3
import io.github.kotlinmania.ring.cpu.intel.getFeatureVaesClmul

public fun Values.getFeatureAdxBmi1Bmi2(): Triple<Adx, Bmi1, Bmi2>? =
    run {
        val matchVal = Triple(this.getFeatureAdx(), this.getFeatureBmi1(), this.getFeatureBmi2())
        when {
            matchVal.first != null && matchVal.second != null && matchVal.third != null -> {
                val a = matchVal.first!!
                val b = matchVal.second!!
                val c = matchVal.third!!
                Triple(a, b, c)
            }
            else -> null
        }
    }

public actual fun Features.getFeatureAesSsse3(): Pair<Aes, Ssse3>? = this.values().getFeatureAesSsse3()

public actual fun Features.getFeatureAvx(): Avx? = this.values().getFeatureAvx()

public actual fun Features.getFeatureSsse3(): Ssse3? = this.values().getFeatureSsse3()

public actual fun Features.getFeatureAesSsse3ClMulSsse3(): Pair<Pair<Aes, Ssse3>, Pair<ClMul, Ssse3>>? = this.values().getFeatureAesSsse3ClMulSsse3()

public actual fun Features.getFeatureAvx2VaesClmul(): Pair<Avx2, VAesClmul>? = this.values().getFeatureAvx2VaesClmul()

public actual fun Features.getFeatureClMulAvxMovbe(): Triple<ClMul, Avx, Movbe>? = this.values().getFeatureClMulAvxMovbe()

public actual fun Features.getFeatureClMulSsse3(): Pair<ClMul, Ssse3>? = this.values().getFeatureClMulSsse3()

public actual fun Features.getFeatureAvx2(): Avx2? = this.values().getFeatureAvx2()

public actual fun Features.getFeatureSse41(): Sse41? = this.values().getFeatureSse41()

public actual fun Features.getFeatureAvx2Bmi2(): Pair<Avx2, Bmi2>? = this.values().getFeatureAvx2Bmi2()

public actual fun Features.getFeatureAdxBmi2(): Pair<Adx, Bmi2>? = this.values().getFeatureAdxBmi2()

public actual fun Features.getFeatureShaSsse3(): Pair<Sha, Ssse3>? = this.values().getFeatureShaSsse3()

public actual fun Features.getFeatureAvxIntelCpu(): Pair<Avx, IntelCpu>? = this.values().getFeatureAvxIntelCpu()

public fun Features.getFeatureAdxBmi1Bmi2(): Triple<Adx, Bmi1, Bmi2>? = this.values().getFeatureAdxBmi1Bmi2()

public actual fun Features.getFeatureAes(): Aes? = this.values().getFeatureAes()

public actual fun Features.getFeatureVaesClmul(): VAesClmul? = this.values().getFeatureVaesClmul()

public actual fun Features.getFeatureClMul(): ClMul? = this.values().getFeatureClMul()

public actual fun Features.getFeatureMovbe(): Movbe? = this.values().getFeatureMovbe()

public actual fun Features.getFeatureBmi2(): Bmi2? = this.values().getFeatureBmi2()

public actual fun Features.getFeatureAdx(): Adx? = this.values().getFeatureAdx()

public actual fun Features.getFeatureSha(): Sha? = this.values().getFeatureSha()

public actual fun Features.getFeatureIntelCpu(): IntelCpu? = this.values().getFeatureIntelCpu()

public fun Features.getFeatureBmi1(): Bmi1? = this.values().getFeatureBmi1()
