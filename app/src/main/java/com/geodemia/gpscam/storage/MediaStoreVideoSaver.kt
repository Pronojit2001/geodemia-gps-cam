package com.geodemia.gpscam.storage

import android.content.ContentValues
import android.content.Context
import android.location.Location
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.MediaStore
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.MediaStoreOutputOptions
import androidx.camera.video.OutputOptions
import com.geodemia.gpscam.location.LocationFix
import java.io.File

/**
 * Prepares output targets for CameraX video recording under
 * Movies/GeodemiaGPSCamera and registers legacy API 26-28 files in MediaStore.
 */
object MediaStoreVideoSaver {
    private const val RELATIVE_DIR = "GeodemiaGPSCamera"

    sealed interface VideoTarget {
        val outputOptions: OutputOptions
        val displayName: String

        data class Scoped(
            override val outputOptions: MediaStoreOutputOptions,
            override val displayName: String
        ) : VideoTarget

        data class Legacy(
            override val outputOptions: FileOutputOptions,
            val file: File,
            override val displayName: String
        ) : VideoTarget
    }

    fun prepareTarget(context: Context, displayName: String, fix: LocationFix?): VideoTarget {
        val location = fix?.let {
            Location("gps").apply {
                latitude = it.latitude
                longitude = it.longitude
                it.altitudeMeters?.let { alt -> altitude = alt }
                time = it.timestampEpochMs
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, displayName)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/$RELATIVE_DIR")
            }
            val options = MediaStoreOutputOptions.Builder(
                context.contentResolver,
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            ).setContentValues(values)
                .apply { if (location != null) setLocation(location) }
                .build()
            return VideoTarget.Scoped(options, displayName)
        } else {
            @Suppress("DEPRECATION")
            val moviesDir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES),
                RELATIVE_DIR
            )
            if (!moviesDir.exists()) moviesDir.mkdirs()
            val destFile = uniqueFile(moviesDir, displayName)
            val options = FileOutputOptions.Builder(destFile)
                .apply { if (location != null) setLocation(location) }
                .build()
            return VideoTarget.Legacy(options, destFile, destFile.name)
        }
    }

    @Suppress("DEPRECATION")
    fun registerLegacy(context: Context, file: File, durationMs: Long): Uri? {
        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, file.name)
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            put(MediaStore.Video.Media.DATA, file.absolutePath)
            put(MediaStore.Video.Media.DURATION, durationMs)
        }
        return context.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
    }

    fun querySizeBytes(context: Context, uri: Uri): Long = runCatching {
        context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { it.length } ?: 0L
    }.getOrDefault(0L)

    fun copyToFolder(context: Context, treeUri: Uri, sourceUri: Uri, displayName: String, galleryUri: Uri? = null): Boolean = runCatching {
        val resolver = context.contentResolver
        val parent = DocumentsContract.buildDocumentUriUsingTree(treeUri, DocumentsContract.getTreeDocumentId(treeUri))
        val doc = DocumentsContract.createDocument(resolver, parent, "video/mp4", displayName) ?: return false
        val wrote = runCatching {
            resolver.openInputStream(sourceUri)?.use { input ->
                resolver.openOutputStream(doc)?.use { out -> input.copyTo(out) }
            } != null
        }.getOrDefault(false)
        if (!wrote) runCatching { DocumentsContract.deleteDocument(resolver, doc) }
        if (wrote && galleryUri != null) {
            context.applicationContext.getSharedPreferences("folder_copies", Context.MODE_PRIVATE)
                .edit().putString(galleryUri.toString(), doc.toString()).apply()
        }
        wrote
    }.getOrDefault(false)

    private fun uniqueFile(dir: File, displayName: String): File {
        val base = displayName.substringBeforeLast('.')
        val ext = displayName.substringAfterLast('.', "mp4")
        var candidate = File(dir, displayName)
        var i = 2
        while (candidate.exists()) candidate = File(dir, "${base}_$i.$ext").also { i++ }
        return candidate
    }
}
