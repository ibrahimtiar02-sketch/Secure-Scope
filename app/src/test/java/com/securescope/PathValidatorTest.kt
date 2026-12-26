package com.securescope

import com.securescope.core.common.PathValidationResult
import com.securescope.core.common.PathValidator
import com.securescope.domain.models.ImportLimits
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PathValidatorTest {

    @Test
    fun acceptsValidRelativePath() {
        val result = PathValidator.validateRelativePath("app/src/main/MainActivity.kt")
        assertTrue(result is PathValidationResult.Valid)
        val valid = result as PathValidationResult.Valid
        assertEquals("app/src/main/MainActivity.kt", valid.normalizedRelativePath)
        assertEquals(4, valid.depth)
    }

    @Test
    fun rejectsTraversalSegments() {
        assertTrue(PathValidator.validateRelativePath("../secret.txt") is PathValidationResult.Rejected)
        assertTrue(PathValidator.validateRelativePath("a/../../etc/passwd") is PathValidationResult.Rejected)
        assertTrue(PathValidator.validateRelativePath("a/./b.kt") is PathValidationResult.Rejected)
    }

    @Test
    fun rejectsAbsoluteAndDrivePaths() {
        assertTrue(PathValidator.validateRelativePath("/etc/passwd") is PathValidationResult.Rejected)
        assertTrue(PathValidator.validateRelativePath("C:\\Windows\\System32") is PathValidationResult.Rejected)
        assertTrue(PathValidator.validateRelativePath("//server/share/file") is PathValidationResult.Rejected)
    }

    @Test
    fun rejectsNullByteAndEmptyPaths() {
        assertTrue(PathValidator.validateRelativePath("") is PathValidationResult.Rejected)
        assertTrue(PathValidator.validateRelativePath("   ") is PathValidationResult.Rejected)
        assertTrue(PathValidator.validateRelativePath("file\u0000.kt") is PathValidationResult.Rejected)
    }

    @Test
    fun rejectsExcessiveDepthAndLength() {
        val limits = ImportLimits(maxNestingDepth = 3, maxPathLength = 20)
        assertTrue(PathValidator.validateRelativePath("a/b/c/d.txt", limits) is PathValidationResult.Rejected)
        assertTrue(PathValidator.validateRelativePath("very_long_filename_exceeding_limit.kt", limits) is PathValidationResult.Rejected)
    }
}
