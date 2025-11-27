package com.example.filemanage.utils

import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.DocumentsContract

object PathUtils {
    fun treeUriToPath(context: Context, uri: Uri): String? {
        return try {
            val docId = DocumentsContract.getTreeDocumentId(uri)
            val parts = docId.split(":", limit = 2)
            val volume = parts.getOrNull(0) ?: return null
            val relativePath = parts.getOrNull(1) ?: ""
            when (volume.lowercase()) {
                "primary" -> {
                    val base = Environment.getExternalStorageDirectory().absolutePath
                    if (relativePath.isEmpty()) base else "$base/${relativePath}"
                }
                else -> {
                    val base = "/storage/$volume"
                    if (relativePath.isEmpty()) base else "$base/${relativePath}"
                }
            }
        } catch (e: Exception) {
            null
        }
    }
}

