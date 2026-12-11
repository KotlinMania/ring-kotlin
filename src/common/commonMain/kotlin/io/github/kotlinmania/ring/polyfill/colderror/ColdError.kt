// port-lint: source polyfill/cold_error.rs
package io.github.kotlinmania.ring.polyfill.colderror

private const val COLD_EXHAUSTIVE_ERROR_TEMPLATE: String = "mod \$modName { import superRef.*; public class \$error { \$field: \$valueType } class \$error { \$vis fun new(\$field: \$valueType) -> Self { Self { \$field } } } }"

private const val COLD_EXHAUSTIVE_ERROR_TEMPLATE_1: String = "coldExhaustiveError { class \$modName.\$error with public(superRef) constructor { \$field: \$valueType } }"

private const val COLD_EXHAUSTIVE_ERROR_TEMPLATE_2: String = "mod \$modName { import superRef.*; public sealed class \$error { \$(\$variant(\$valueType)), + } class \$error { \$(public(superRef) fun \$constructor(value: \$valueType) -> Self { Self.\$variant(value) }) + } }"

/**
 * Reduces boilerplate for defining error types where we want the compiler to
 * optimize for the non-error path by assuming constructing an error is
 * unlikely/cold code.
 *
 * WARNING: Every struct/variant must contain some *non-constant* value so
 * that the "invariant code" pass of the compiler doesn't recognize the
 * constructor as being "invariant code" and optimizing it away;
 * although such optimization would be nice to take advantage of, it
 * seems to lose the `@cold` attribute.
 *
 * Constructor functions ar marked `public(super)` to ensure that instances can
 * only be constructed from within the enclosing module (and its submodules).
 *
 * Note: @inline(never) is required to avoid the (MIR?) optimizer inlining
 * away the function call and losing the `@cold` attribute in the process.
 * We'd otherwise maybe prefer all constructors to be inline.
 *
 * The type is defined in its own submodule `# modName` to hide the
 * variant/struct constructor, ensuring instances are only constructed
 * through the generated `$ constructor` functions. The constructor methods
 * work around the lack of the ability to mark an enum variant `@cold` and
 * `@inline(never)`.
 */

internal fun coldExhaustiveError(modName: String = "", error: String = "", vis: String = "", field: String = "", valueType: String = "", constructor: String = "", variant: String = "", clause: String = ""): String =
    when {
        clause == "class with constructor" && modName.isNotEmpty() && error.isNotEmpty() && vis.isNotEmpty() && field.isNotEmpty() && valueType.isNotEmpty() -> arrayOf("\$modName" to modName, "\$error" to error, "\$vis" to vis, "\$field" to field, "\$valueType" to valueType).fold(COLD_EXHAUSTIVE_ERROR_TEMPLATE) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "sealed class = >" && modName.isNotEmpty() && error.isNotEmpty() && constructor.isNotEmpty() && variant.isNotEmpty() && valueType.isNotEmpty() -> arrayOf("\$modName" to modName, "\$error" to error, "\$constructor" to constructor, "\$variant" to variant, "\$valueType" to valueType).fold(COLD_EXHAUSTIVE_ERROR_TEMPLATE_2) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "class" && modName.isNotEmpty() && error.isNotEmpty() && field.isNotEmpty() && valueType.isNotEmpty() -> arrayOf("\$modName" to modName, "\$error" to error, "\$field" to field, "\$valueType" to valueType).fold(COLD_EXHAUSTIVE_ERROR_TEMPLATE_1) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        else -> ""
    }
