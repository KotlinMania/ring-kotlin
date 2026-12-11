// port-lint: source prefixed.rs
package io.github.kotlinmania.ring.prefixed

internal const val CFG_TARGET_ARCH_AARCH64: Boolean = true

internal const val CFG_TARGET_ENDIAN_LITTLE: Boolean = true

internal const val CFG_TARGET_ARCH_ARM: Boolean = true

internal const val CFG_TARGET_ARCH_X86: Boolean = true

internal const val CFG_TARGET_ARCH_X86_64: Boolean = true

private const val CORE_NAME_AND_VERSION_TEMPLATE: String = "concat(env(\"CARGO_PKG_NAME\"), \"_core_\", env(\"CARGO_PKG_VERSION_MAJOR\"), \"_\", env(\"CARGO_PKG_VERSION_MINOR\"), \"_\", env(\"CARGO_PKG_VERSION_PATCH\"), \"_\", env(\"CARGO_PKG_VERSION_PRE\"),)"

private const val PREFIX_TEMPLATE: String = "concat(coreNameAndVersion(), \"_\")"

private const val PREFIXED_EXTERN_TEMPLATE: String = "extern \"C\" { \$(prefixedItem { linkName \$name { \$() * \$vis fun \$name(\$(\$argPat: \$argTy), *) \$(-> \$retTy) ?; } }) + }"

private const val PREFIXED_EXTERN_TEMPLATE_1: String = "extern \"C\" { prefixedItem { linkName \$name { \$() * \$vis static \$name: \$typ; } } }"

private const val PREFIXED_EXTERN_TEMPLATE_2: String = "extern \"C\" { prefixedItem { linkName \$name { \$() * \$vis static var \$name: \$typ; } } }"

private const val PREFIXED_EXPORT_TEMPLATE: String = "prefixedItem { exportName \$name { \$() * \$vis unsafe extern \"C\" fun \$name(\$(\$argPat: \$argTy), *) \$body } }"

private const val PREFIXED_ITEM_TEMPLATE: String = "\$item"

internal fun coreNameAndVersion(): String =
    CORE_NAME_AND_VERSION_TEMPLATE

internal fun prefix(): String =
    PREFIX_TEMPLATE

internal fun prefixedExtern(meta: String = "", vis: String = "", name: String = "", argPat: String = "", argTy: String = "", retTy: String = "", typ: String = "", clause: String = ""): String =
    when {
        clause == "# - >" && meta.isNotEmpty() && vis.isNotEmpty() && name.isNotEmpty() && argPat.isNotEmpty() && argTy.isNotEmpty() && retTy.isNotEmpty() -> arrayOf("\$vis" to vis, "\$name" to name, "\$argPat" to argPat, "\$argTy" to argTy, "\$retTy" to retTy).fold(PREFIXED_EXTERN_TEMPLATE) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "# static" && meta.isNotEmpty() && vis.isNotEmpty() && name.isNotEmpty() && typ.isNotEmpty() -> arrayOf("\$vis" to vis, "\$name" to name, "\$typ" to typ).fold(PREFIXED_EXTERN_TEMPLATE_1) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "# static var" && meta.isNotEmpty() && vis.isNotEmpty() && name.isNotEmpty() && typ.isNotEmpty() -> arrayOf("\$vis" to vis, "\$name" to name, "\$typ" to typ).fold(PREFIXED_EXTERN_TEMPLATE_2) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        else -> ""
    }

internal fun prefixedExport(meta: String = "", vis: String = "", name: String = "", argPat: String = "", argTy: String = "", body: String = ""): String =
    if (meta.isEmpty()) {
        if (!((CFG_TARGET_ARCH_AARCH64 && CFG_TARGET_ENDIAN_LITTLE) || (CFG_TARGET_ARCH_ARM && CFG_TARGET_ENDIAN_LITTLE) || CFG_TARGET_ARCH_X86 || CFG_TARGET_ARCH_X86_64)) {
            arrayOf("\$vis" to vis, "\$name" to name, "\$argPat" to argPat, "\$argTy" to argTy, "\$body" to body).fold(PREFIXED_EXPORT_TEMPLATE) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        } else {
            ""
        }
    } else {
        if (!((CFG_TARGET_ARCH_AARCH64 && CFG_TARGET_ENDIAN_LITTLE) || (CFG_TARGET_ARCH_ARM && CFG_TARGET_ENDIAN_LITTLE) || CFG_TARGET_ARCH_X86 || CFG_TARGET_ARCH_X86_64)) {
            arrayOf("\$vis" to vis, "\$name" to name, "\$argPat" to argPat, "\$argTy" to argTy, "\$body" to body).fold(PREFIXED_EXPORT_TEMPLATE) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        } else {
            ""
        }
    }

internal fun prefixedItem(attr: String = "", name: String = "", item: String = ""): String =
    if (attr.isEmpty() && name.isEmpty()) {
        PREFIXED_ITEM_TEMPLATE.replace("\$item", item)
    } else {
        PREFIXED_ITEM_TEMPLATE.replace("\$item", item)
    }
