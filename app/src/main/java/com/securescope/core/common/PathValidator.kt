package com.securescope.core.common

import com.securescope.domain.models.ImportLimits

sealed interface PathValidationResult {
    data class Valid(val normalizedRelativePath: String, val depth: Int) : PathValidationResult
    data class Rejected(val reason: String) : PathValidationResult
}

/**
 * Guards against path traversal, null-byte injection, URL-encoded traversal,
 * absolute paths, drive prefixes, control characters, excessive nesting depth,
 * and excessive path length.
 */
object PathValidator {

    private val encodedTraversalPattern = Regex("(?i)(%2e%2e|%00|%2f|%5c)")

    fun validateRelativePath(
        rawPath: String,
        limits: ImportLimits = ImportLimits()
    ): PathValidationResult {
        if (rawPath.isBlank()) {
            return PathValidationResult.Rejected("Path is empty.")
        }
        if (rawPath.contains('\u0000')) {
            return PathValidationResult.Rejected("Path contains null byte.")
        }
        if (encodedTraversalPattern.containsMatchIn(rawPath)) {
            return PathValidationResult.Rejected("Path contains forbidden percent-encoded traversal or separator sequence.")
        }
        if (rawPath.length > limits.maxPathLength) {
            return PathValidationResult.Rejected("Path exceeds max length (${limits.maxPathLength}).")
        }

        val slashNormalized = rawPath.replace('\\', '/')

        if (slashNormalized.startsWith("/") || slashNormalized.startsWith("//")) {
            return PathValidationResult.Rejected("Absolute paths are not allowed.")
        }
        if (slashNormalized.matches(Regex("^[A-Za-z]:.*"))) {
            return PathValidationResult.Rejected("Drive-prefixed paths are not allowed.")
        }

        val segments = slashNormalized.split('/').filter { it.isNotEmpty() }
        if (segments.isEmpty()) {
            return PathValidationResult.Rejected("Path resolves to empty.")
        }
        for (seg in segments) {
            if (seg == ".." || seg == ".") {
                return PathValidationResult.Rejected("Relative traversal segment '$seg' is not allowed.")
            }
            if (seg.any { it.code < 0x20 || it.code == 0x7F }) {
                return PathValidationResult.Rejected("Path contains control characters.")
            }
        }

        val depth = segments.size
        if (depth > limits.maxNestingDepth) {
            return PathValidationResult.Rejected("Path nesting depth ($depth) exceeds limit (${limits.maxNestingDepth}).")
        }

        return PathValidationResult.Valid(
            normalizedRelativePath = segments.joinToString("/"),
            depth = depth
        )
    }
}
