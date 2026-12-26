package com.securescope.core.fileaccess

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import com.securescope.core.common.AppResult
import com.securescope.core.common.HashUtils
import com.securescope.core.common.PathValidationResult
import com.securescope.core.common.PathValidator
import com.securescope.core.common.StreamSizeLimitExceededException
import com.securescope.core.logging.SecureLogger
import com.securescope.core.security.ReadOnlyGuard
import com.securescope.domain.models.FileInspectionStatus
import com.securescope.domain.models.FileRecord
import com.securescope.domain.models.ImportLimits
import com.securescope.domain.models.ImportSummary
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.util.UUID
import kotlin.coroutines.coroutineContext

data class ImportProgress(
    val discovered: Int,
    val indexed: Int,
    val skippedOrFailed: Int
)

/**
 * Hardened Read-Only project importer built on Android Storage Access Framework (SAF).
 * - Never writes, modifies, or deletes original project files.
 * - Never executes imported code or build scripts.
 * - Guards against directory cycles, unbounded queue growth, traversal names, and unknown sizes.
 * - Computes streaming SHA-256 hashes with cooperative coroutine cancellation.
 */
class SafProjectImporter(private val context: Context) {

    fun takeReadOnlyPermission(uri: Uri): Boolean {
        if (!ReadOnlyGuard.isSafeSourceScheme(uri.scheme)) return false
        return try {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            true
        } catch (e: SecurityException) {
            SecureLogger.warn("SafImporter", "Persistable read permission not granted.")
            false
        }
    }

    fun hasReadPermission(uri: Uri): Boolean =
        context.contentResolver.persistedUriPermissions.any {
            it.uri == uri && it.isReadPermission
        }

    fun releaseReadPermission(uri: Uri) {
        try {
            context.contentResolver.releasePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (e: SecurityException) {
            SecureLogger.warn("SafImporter", "No persistable read permission to release.")
        }
    }

    suspend fun importFromUri(
        projectId: String,
        sourceUri: Uri,
        isDirectory: Boolean,
        limits: ImportLimits = ImportLimits(),
        onProgress: (ImportProgress) -> Unit = {}
    ): AppResult<Pair<List<FileRecord>, ImportSummary>> = withContext(Dispatchers.IO) {
        if (!ReadOnlyGuard.isSafeSourceScheme(sourceUri.scheme)) {
            return@withContext AppResult.Failure("Only content:// SAF URIs are accepted.")
        }

        val records = mutableListOf<FileRecord>()
        val visitedDirs = mutableSetOf<String>()
        var discovered = 0
        var indexed = 0
        var skippedSize = 0
        var skippedPath = 0
        var skippedDepth = 0
        var inaccessible = 0
        var errors = 0
        var cancelled = false

        try {
            val root = if (isDirectory) {
                DocumentFile.fromTreeUri(context, sourceUri)
            } else {
                DocumentFile.fromSingleUri(context, sourceUri)
            }

            if (root == null || !root.exists()) {
                return@withContext AppResult.Failure("Selected source is missing or inaccessible.")
            }

            val queue = ArrayDeque<Pair<DocumentFile, String>>()
            if (isDirectory) {
                queue.add(root to "")
            } else {
                queue.add(root to (root.name ?: "imported_file"))
            }

            while (queue.isNotEmpty()) {
                coroutineContext.ensureActive()

                if (discovered >= limits.maxFileCount) {
                    SecureLogger.warn("SafImporter", "Reached max file count limit (${limits.maxFileCount}).")
                    break
                }

                val (doc, relPath) = queue.removeFirst()

                if (doc.isDirectory) {
                    val dirKey = doc.uri.toString()
                    if (!visitedDirs.add(dirKey)) {
                        SecureLogger.warn("SafImporter", "Skipped repeated directory URI (cycle guard).")
                        continue
                    }

                    val children = try {
                        doc.listFiles()
                    } catch (e: SecurityException) {
                        inaccessible++
                        emptyArray()
                    }
                    for (child in children) {
                        coroutineContext.ensureActive()
                        if (discovered + queue.size >= limits.maxFileCount) {
                            SecureLogger.warn("SafImporter", "Stopped expanding directory at max queue/file cap.")
                            break
                        }
                        val childName = child.name ?: continue
                        val childPath = if (relPath.isEmpty()) childName else "$relPath/$childName"
                        val dirPathCheck = PathValidator.validateRelativePath(childPath, limits)
                        if (dirPathCheck is PathValidationResult.Rejected) {
                            discovered++
                            if (dirPathCheck.reason.contains("depth", ignoreCase = true)) {
                                skippedDepth++
                                records += FileRecord(
                                    id = UUID.randomUUID().toString(),
                                    projectId = projectId,
                                    relativePath = childPath.take(limits.maxPathLength),
                                    fileSize = 0L,
                                    fileType = if (child.isDirectory) "directory" else "unknown",
                                    contentHash = null,
                                    inspectionStatus = FileInspectionStatus.SKIPPED_DEPTH_LIMIT
                                )
                            } else {
                                skippedPath++
                                records += FileRecord(
                                    id = UUID.randomUUID().toString(),
                                    projectId = projectId,
                                    relativePath = childPath.take(limits.maxPathLength),
                                    fileSize = 0L,
                                    fileType = if (child.isDirectory) "directory" else "unknown",
                                    contentHash = null,
                                    inspectionStatus = FileInspectionStatus.SKIPPED_PATH_REJECTED
                                )
                            }
                            continue
                        }
                        queue.add(child to (dirPathCheck as PathValidationResult.Valid).normalizedRelativePath)
                    }
                    continue
                }

                discovered++
                val pathValidation = PathValidator.validateRelativePath(relPath, limits)
                if (pathValidation is PathValidationResult.Rejected) {
                    skippedPath++
                    records += FileRecord(
                        id = UUID.randomUUID().toString(),
                        projectId = projectId,
                        relativePath = relPath.take(limits.maxPathLength),
                        fileSize = doc.length().coerceAtLeast(0L),
                        fileType = doc.type ?: "unknown",
                        contentHash = null,
                        inspectionStatus = FileInspectionStatus.SKIPPED_PATH_REJECTED
                    )
                    onProgress(ImportProgress(discovered, indexed, skippedSize + skippedPath + skippedDepth + inaccessible + errors))
                    continue
                }

                val validPath = (pathValidation as PathValidationResult.Valid).normalizedRelativePath
                val rawLength = doc.length()
                val sizeBytes = rawLength.coerceAtLeast(0L)

                if (rawLength > limits.maxFileSizeBytes) {
                    skippedSize++
                    records += FileRecord(
                        id = UUID.randomUUID().toString(),
                        projectId = projectId,
                        relativePath = validPath,
                        fileSize = sizeBytes,
                        fileType = doc.type ?: inferTypeFromExtension(validPath),
                        contentHash = null,
                        inspectionStatus = FileInspectionStatus.SKIPPED_SIZE_LIMIT
                    )
                    onProgress(ImportProgress(discovered, indexed, skippedSize + skippedPath + skippedDepth + inaccessible + errors))
                    continue
                }

                if (!doc.canRead()) {
                    inaccessible++
                    records += FileRecord(
                        id = UUID.randomUUID().toString(),
                        projectId = projectId,
                        relativePath = validPath,
                        fileSize = sizeBytes,
                        fileType = doc.type ?: inferTypeFromExtension(validPath),
                        contentHash = null,
                        inspectionStatus = FileInspectionStatus.INACCESSIBLE
                    )
                    onProgress(ImportProgress(discovered, indexed, skippedSize + skippedPath + skippedDepth + inaccessible + errors))
                    continue
                }

                try {
                    val mode = "r"
                    check(ReadOnlyGuard.assertReadOnlyMode(mode)) { "Non-read-only mode blocked." }
                    val hash = context.contentResolver.openInputStream(doc.uri)?.use { stream ->
                        HashUtils.sha256Hex(
                            input = stream,
                            maxBytes = limits.maxFileSizeBytes,
                            shouldContinue = { coroutineContext.isActive }
                        )
                    } ?: throw IllegalStateException("Null input stream")

                    indexed++
                    records += FileRecord(
                        id = UUID.randomUUID().toString(),
                        projectId = projectId,
                        relativePath = validPath,
                        fileSize = sizeBytes,
                        fileType = doc.type ?: inferTypeFromExtension(validPath),
                        contentHash = hash,
                        inspectionStatus = FileInspectionStatus.INDEXED
                    )
                } catch (ce: CancellationException) {
                    throw ce
                } catch (_: StreamSizeLimitExceededException) {
                    skippedSize++
                    records += FileRecord(
                        id = UUID.randomUUID().toString(),
                        projectId = projectId,
                        relativePath = validPath,
                        fileSize = sizeBytes,
                        fileType = doc.type ?: inferTypeFromExtension(validPath),
                        contentHash = null,
                        inspectionStatus = FileInspectionStatus.SKIPPED_SIZE_LIMIT
                    )
                } catch (_: SecurityException) {
                    inaccessible++
                    records += FileRecord(
                        id = UUID.randomUUID().toString(),
                        projectId = projectId,
                        relativePath = validPath,
                        fileSize = sizeBytes,
                        fileType = doc.type ?: inferTypeFromExtension(validPath),
                        contentHash = null,
                        inspectionStatus = FileInspectionStatus.INACCESSIBLE
                    )
                } catch (e: Exception) {
                    errors++
                    SecureLogger.warn("SafImporter", "Failed reading file entry safely: ${e.javaClass.simpleName}")
                    records += FileRecord(
                        id = UUID.randomUUID().toString(),
                        projectId = projectId,
                        relativePath = validPath,
                        fileSize = sizeBytes,
                        fileType = doc.type ?: inferTypeFromExtension(validPath),
                        contentHash = null,
                        inspectionStatus = FileInspectionStatus.ERROR
                    )
                }

                onProgress(ImportProgress(discovered, indexed, skippedSize + skippedPath + skippedDepth + inaccessible + errors))
            }
        } catch (_: CancellationException) {
            cancelled = true
            SecureLogger.info("SafImporter", "Project import cancelled safely by user.")
        } catch (e: Exception) {
            SecureLogger.error("SafImporter", "Import failed safely.", e)
            return@withContext AppResult.Failure("Failed to inspect selected project source.", e)
        }

        val summary = ImportSummary(
            projectId = projectId,
            totalDiscovered = discovered,
            indexedCount = indexed,
            skippedSizeLimit = skippedSize,
            skippedPathRejected = skippedPath,
            skippedDepthLimit = skippedDepth,
            inaccessibleCount = inaccessible,
            errorCount = errors,
            cancelled = cancelled
        )
        AppResult.Success(records to summary)
    }

    private fun inferTypeFromExtension(path: String): String =
        path.substringAfterLast('.', missingDelimiterValue = "").lowercase()
            .ifEmpty { "unknown" }
}
