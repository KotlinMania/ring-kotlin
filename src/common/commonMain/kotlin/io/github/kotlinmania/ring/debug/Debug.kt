// port-lint: source debug.rs
package io.github.kotlinmania.ring.debug

import io.github.kotlinmania.rustlang.core.convert.AsRef
import io.github.kotlinmania.rustlang.core.fmt.DebugTuple
import io.github.kotlinmania.rustlang.core.fmt.Error
import io.github.kotlinmania.rustlang.core.result.Result

public fun writeHexTuple(fmt: StringBuilder, typeName: String, value: AsRef<List<UByte>>): Result<Unit, Error> =
    run {
        DebugTuple(fmt, typeName).field(HexStr(value.asRef())).finish()
        Result.Ok<Unit, Error>(Unit)
    }

public open class HexStr(
    public var value: List<UByte>,
) {
    public var field0: List<UByte>
        get() = value
        set(v) {
            value = v
        }

    public open fun fmt(fmt: StringBuilder): Result<Unit, Error> {
        fmt.append("\"")
        when (val tryResult = writeHexBytes(fmt, this.value)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, Error>(tryResult.errValue())
        }
        fmt.append("\"")
        return Result.Ok<Unit, Error>(Unit)
    }

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object
}

public fun writeHexBytes(fmt: StringBuilder, bytes: List<UByte>): Result<Unit, Error> {
    for (byte in bytes) {
        fmt.append("${byte.toString(16).padStart(2, '0')}")
    }
    return Result.Ok<Unit, Error>(Unit)
}
