// port-lint: source cpu.rs
package io.github.kotlinmania.ring.cpu

import io.github.kotlinmania.ring.polyfill.notsend.NotSend

public interface GetFeature<T> {
    public fun getFeature(): T?
}

public fun Values.getFeature(): Unit? = Unit

public fun <A, B> Values.getFeatureAB(): Pair<A, B>? =
    run {
        val matchVal = Pair(this.getFeatureAB(), this.getFeatureAB())
        when {
            matchVal.first != null && matchVal.second != null -> {
                val a = matchVal.first!!
                val b = matchVal.second!!
                Pair(a, b)
            }
            else -> null
        }
    }

public fun <A, B, C> Values.getFeatureABC(): Triple<A, B, C>? =
    run {
        val matchVal = Triple(this.getFeatureABC(), this.getFeatureABC(), this.getFeatureABC())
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

public fun features(): Features = featureflags.getOrInit()

/**
 * A witness indicating that CPU features have been detected and cached.
 *
 * This is a zero-sized type so that it can be "stored" wherever convenient.
 */
public open class Features(
    public var value: NotSend,
) {
    public var field0: NotSend
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): Features = Features(value)

    public open fun values(): Values = Values(values = get(this), cpu = this)

    public companion object {
        // SAFETY: This must only be called after CPU features have been written
        // and synchronized.
        public fun newAfterFeatureFlagsWrittenAndSyncedUnchecked(): Features = Features(NotSend.VALUE)

        public fun newNoFeaturesToDetect(): Features = Features(NotSend.VALUE)
    }
}

public open class Values(
    internal var values: UInt,
    internal var cpu: Features,
) {
    public open fun values(): UInt = this.values

    public open fun cpu(): Features = this.cpu

    public companion object
}

public fun getOrInit(): Features = Features.newNoFeaturesToDetect()

public fun get(cpuFeatures: Features): UInt = STATIC_DETECTED

public val STATIC_DETECTED: UInt = 0u

public val FORCE_DYNAMIC_DETECTION: UInt = 0u

public val CAPS_STATIC: UInt = featureflags.STATIC_DETECTED and featureflags.FORCE_DYNAMIC_DETECTION.inv()

public val FORCE_DYNAMIC_DETECTION_HONORED: Unit = check((CAPS_STATIC and featureflags.FORCE_DYNAMIC_DETECTION) == 0u)
