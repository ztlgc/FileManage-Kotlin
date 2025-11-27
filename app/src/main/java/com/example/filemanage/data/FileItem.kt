package com.example.filemanage.data

import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 文件项数据模型
 */
data class FileItem(
    val name: String,
    val path: String,
    val size: Long,
    val lastModified: Long,
    val isDirectory: Boolean,
    val extension: String,
    val uri: Uri? = null
) {
    /**
     * 获取文件类型
     */
    val fileType: FileType
        get() = when {
            isDirectory -> FileType.FOLDER
            extension in videoExtensions -> FileType.VIDEO
            extension in imageExtensions -> FileType.IMAGE
            extension in documentExtensions -> FileType.DOCUMENT
            extension in audioExtensions -> FileType.AUDIO
            extension == "pdf" -> FileType.PDF
            extension in archiveExtensions -> FileType.ARCHIVE
            extension == "apk" -> FileType.APK
            else -> FileType.OTHER
        }

    /**
     * 格式化文件大小
     */
    fun getFormattedSize(): String {
        if (isDirectory) return ""
        val kb = 1024.0
        val mb = kb * 1024
        val gb = mb * 1024

        return when {
            size >= gb -> String.format("%.1f GB", size / gb)
            size >= mb -> String.format("%.1f MB", size / mb)
            size >= kb -> String.format("%.1f KB", size / kb)
            else -> "$size B"
        }
    }

    /**
     * 格式化修改日期
     */
    fun getFormattedDate(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return dateFormat.format(Date(lastModified))
    }

    companion object {
        private val videoExtensions = setOf("mp4", "avi", "mkv", "mov", "wmv", "flv", "webm", "m4v")
        private val imageExtensions = setOf("jpg", "jpeg", "png", "gif", "bmp", "webp", "svg", "heic")
        private val documentExtensions = setOf("doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "odt", "ods", "odp")
        private val audioExtensions = setOf("mp3", "wav", "flac", "aac", "ogg", "m4a", "wma", "opus")
        private val archiveExtensions = setOf("zip", "rar", "7z", "tar", "gz", "bz2", "xz")

        fun fromFile(file: File): FileItem {
            return FileItem(
                name = file.name,
                path = file.absolutePath,
                size = if (file.isFile) file.length() else 0,
                lastModified = file.lastModified(),
                isDirectory = file.isDirectory,
                extension = file.extension.lowercase(),
                uri = null
            )
        }

        fun fromDocumentFile(doc: DocumentFile): FileItem {
            val name = doc.name ?: ""
            val isDir = doc.isDirectory
            val size = if (isDir) 0 else doc.length()
            val last = doc.lastModified()
            val ext = name.substringAfterLast('.', "").lowercase()
            return FileItem(
                name = name,
                path = doc.uri.toString(),
                size = size,
                lastModified = last,
                isDirectory = isDir,
                extension = ext,
                uri = doc.uri
            )
        }
    }
}

/**
 * 文件类型枚举
 */
enum class FileType {
    FOLDER,
    VIDEO,
    IMAGE,
    DOCUMENT,
    AUDIO,
    PDF,
    ARCHIVE,
    APK,
    OTHER
}
