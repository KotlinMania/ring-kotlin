// port-lint: source deprecated_test.rs
package io.github.kotlinmania.ring.deprecatedtest

public typealias FixedByteRandom = io.github.kotlinmania.ring.testutil.FixedByteRandom

public typealias FixedSliceRandom = io.github.kotlinmania.ring.testutil.FixedSliceRandom

public typealias FixedSliceSequenceRandom = io.github.kotlinmania.ring.testutil.FixedSliceSequenceRandom

private const val TEST_FILE_TEMPLATE: String = "test.File { fileName: \$fileName, contents: includeStr(\$fileName), }"

/**
 * References a test input file.
 */

public fun testFile(fileName: String = ""): String =
    TEST_FILE_TEMPLATE.replace("\$fileName", fileName)
