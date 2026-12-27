package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * Manages strictly app-private media storage inside:
 * - filesDir/MyAIGallery/Images
 * - filesDir/MyAIGallery/Videos
 *
 * Media is NEVER automatically saved to the phone's public Gallery.
 */
class PrivateGalleryManager(private val context: Context) {

    val rootDir: File = File(context.filesDir, "MyAIGallery")
    val imagesDir: File = File(rootDir, "Images")
    val videosDir: File = File(rootDir, "Videos")

    init {
        ensureFoldersExist()
    }

    fun ensureFoldersExist() {
        if (!imagesDir.exists()) imagesDir.mkdirs()
        if (!videosDir.exists()) videosDir.mkdirs()
    }

    fun createVideoFile(baseName: String): File {
        ensureFoldersExist()
        val safeName = sanitizeName(baseName)
        return uniqueFile(videosDir, safeName, "mp4")
    }

    suspend fun saveBitmapToImages(
        bitmap: Bitmap,
        baseName: String
    ): File = withContext(Dispatchers.IO) {
        ensureFoldersExist()
        val target = uniqueFile(imagesDir, sanitizeName(baseName), "png")
        FileOutputStream(target).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        target
    }

    suspend fun importImageFromUri(uri: Uri, baseName: String = "imported_scene"): File? =
        withContext(Dispatchers.IO) {
            ensureFoldersExist()
            val target = uniqueFile(imagesDir, sanitizeName(baseName), "png")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(target).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null
            target
        }

    suspend fun renameFile(currentPath: String, newBaseTitle: String): File? =
        withContext(Dispatchers.IO) {
            val source = File(currentPath)
            if (!source.exists()) return@withContext null
            val parent = source.parentFile ?: return@withContext null
            val ext = source.extension.ifBlank { "bin" }
            val safe = sanitizeName(newBaseTitle)
            var candidate = File(parent, "$safe.$ext")
            var counter = 1
            while (candidate.exists() && candidate.absolutePath != source.absolutePath) {
                candidate = File(parent, "${safe}_$counter.$ext")
                counter++
            }
            if (candidate.absolutePath == source.absolutePath) {
                source
            } else if (source.renameTo(candidate)) {
                candidate
            } else {
                null
            }
        }

    suspend fun deleteFile(path: String): Boolean = withContext(Dispatchers.IO) {
        val file = File(path)
        !file.exists() || file.delete()
    }

    suspend fun clearImages(): Unit = withContext(Dispatchers.IO) {
        imagesDir.listFiles()?.forEach { it.delete() }
    }

    suspend fun clearVideos(): Unit = withContext(Dispatchers.IO) {
        videosDir.listFiles()?.forEach { it.delete() }
    }

    suspend fun clearAll(): Unit = withContext(Dispatchers.IO) {
        clearImages()
        clearVideos()
    }

    fun getFolderDisplayPath(type: MediaType): String = when (type) {
        MediaType.IMAGE -> "MyAIGallery/Images"
        MediaType.VIDEO -> "MyAIGallery/Videos"
    }

    fun getShareUri(filePath: String): Uri {
        val file = File(filePath)
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    fun computeTotalBytes(): Long {
        val imgBytes = imagesDir.listFiles()?.sumOf { it.length() } ?: 0L
        val vidBytes = videosDir.listFiles()?.sumOf { it.length() } ?: 0L
        return imgBytes + vidBytes
    }

    private fun uniqueFile(dir: File, base: String, ext: String): File {
        var file = File(dir, "$base.$ext")
        var counter = 1
        while (file.exists()) {
            file = File(dir, "${base}_$counter.$ext")
            counter++
        }
        return file
    }

    private fun sanitizeName(raw: String): String {
        val cleaned = raw
            .replace(Regex("[^a-zA-Z0-9_\\-\\u0900-\\u097F ]"), "")
            .trim()
            .replace(Regex("\\s+"), "_")
            .take(40)
        return cleaned.ifBlank { "story_${System.currentTimeMillis()}" }
    }
}
