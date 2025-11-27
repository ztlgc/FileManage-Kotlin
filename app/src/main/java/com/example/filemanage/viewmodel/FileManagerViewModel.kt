package com.example.filemanage.viewmodel

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.filemanage.data.FileItem
import com.example.filemanage.data.SizeFilter
import com.example.filemanage.data.SortOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * 文件管理 ViewModel
 */
class FileManagerViewModel : ViewModel() {
    
    // UI 状态
    var fileItems by mutableStateOf<List<FileItem>>(emptyList())
        private set
    
    var currentPath by mutableStateOf("/storage/emulated/0/Download")
        private set
    
    var searchQuery by mutableStateOf("")
        private set
    
    var sortOption by mutableStateOf(SortOption.DATE_DESC)
        private set
    
    var sizeFilter by mutableStateOf(SizeFilter.ALL)
        private set
    
    var isLoading by mutableStateOf(false)
        private set
    
    var isSelectionMode by mutableStateOf(false)
        private set
    
    var selectedFiles by mutableStateOf<Set<String>>(emptySet())
        private set
    
    var errorMessage by mutableStateOf<String?>(null)
        private set

    /**
     * 扫描指定路径的文件
     */
    fun scanFiles(path: String = currentPath) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            
            try {
                val files = withContext(Dispatchers.IO) {
                    val directory = File(path)
                    if (!directory.exists() || !directory.isDirectory) {
                        throw IllegalArgumentException("路径不存在或不是目录")
                    }
                    
                    directory.listFiles()?.map { FileItem.fromFile(it) } ?: emptyList()
                }
                
                currentPath = path
                fileItems = filterAndSortFiles(files)
            } catch (e: Exception) {
                errorMessage = "扫描文件失败: ${e.message}"
                fileItems = emptyList()
            } finally {
                isLoading = false
            }
        }
    }

    /**
     * 通过 SAF 的树 Uri 扫描文件
     */
    fun scanFilesFromTreeUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            try {
                val files = withContext(Dispatchers.IO) {
                    val tree = DocumentFile.fromTreeUri(context, uri)
                        ?: throw IllegalArgumentException("无法访问所选文件夹")
                    tree.listFiles().map { FileItem.fromDocumentFile(it) }
                }

                currentPath = uri.toString()
                fileItems = filterAndSortFiles(files)
            } catch (e: Exception) {
                errorMessage = "扫描文件失败: ${e.message}"
                fileItems = emptyList()
            } finally {
                isLoading = false
            }
        }
    }

    /**
     * 返回上一级目录
     */
    fun navigateUp() {
        val parentPath = File(currentPath).parent
        if (parentPath != null && File(parentPath).exists()) {
            scanFiles(parentPath)
        }
    }

    /**
     * 更新搜索关键词
     */
    fun updateSearchQuery(query: String) {
        searchQuery = query
        fileItems = filterAndSortFiles(fileItems)
    }

    /**
     * 更新排序方式
     */
    fun updateSortOption(option: SortOption) {
        sortOption = option
        fileItems = filterAndSortFiles(fileItems)
    }

    /**
     * 更新筛选
     */
    fun updateSizeFilter(filter: SizeFilter) {
        sizeFilter = filter
        fileItems = filterAndSortFiles(fileItems)
    }

    /**
     * 切换选择模式
     */
    fun toggleSelectionMode() {
        isSelectionMode = !isSelectionMode
        if (!isSelectionMode) {
            selectedFiles = emptySet()
        }
    }

    /**
     * 切换文件选择状态
     */
    fun toggleFileSelection(path: String) {
        selectedFiles = if (selectedFiles.contains(path)) {
            selectedFiles - path
        } else {
            selectedFiles + path
        }
    }

    /**
     * 全选/取消全选
     */
    fun toggleSelectAll() {
        selectedFiles = if (selectedFiles.size == fileItems.size) {
            emptySet()
        } else {
            fileItems.map { it.path }.toSet()
        }
    }

    /**
     * 删除选中的文件
     */
    fun deleteSelectedFiles(context: Context) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    selectedFiles.forEach { path ->
                        if (path.startsWith("content://")) {
                            val uri = Uri.parse(path)
                            DocumentFile.fromSingleUri(context, uri)?.delete()
                        } else {
                            File(path).delete()
                        }
                    }
                }
                selectedFiles = emptySet()
                if (currentPath.startsWith("content://")) {
                    scanFilesFromTreeUri(context, Uri.parse(currentPath))
                } else {
                    scanFiles(currentPath)
                }
            } catch (e: Exception) {
                errorMessage = "删除文件失败: ${e.message}"
            }
        }
    }

    /**
     * 筛选和排序文件
     */
    private fun filterAndSortFiles(files: List<FileItem>): List<FileItem> {
        var result = files
        
        // 应用搜索筛选
        if (searchQuery.isNotEmpty()) {
            result = result.filter { 
                it.name.contains(searchQuery, ignoreCase = true) 
            }
        }
        
        // 应用大小筛选
        result = result.filter { sizeFilter.matches(it.size) }
        
        // 应用排序
        result = when (sortOption) {
            SortOption.NAME_ASC -> result.sortedBy { it.name.lowercase() }
            SortOption.NAME_DESC -> result.sortedByDescending { it.name.lowercase() }
            SortOption.SIZE_ASC -> result.sortedBy { it.size }
            SortOption.SIZE_DESC -> result.sortedByDescending { it.size }
            SortOption.DATE_ASC -> result.sortedBy { it.lastModified }
            SortOption.DATE_DESC -> result.sortedByDescending { it.lastModified }
        }
        
        return result
    }

    /**
     * 计算文件总大小
     */
    fun getTotalSize(): String {
        val totalBytes = fileItems.sumOf { it.size }
        val gb = 1024.0 * 1024 * 1024
        val mb = 1024.0 * 1024
        
        return when {
            totalBytes >= gb -> String.format("%.1f GB", totalBytes / gb)
            totalBytes >= mb -> String.format("%.1f MB", totalBytes / mb)
            else -> String.format("%.1f KB", totalBytes / 1024.0)
        }
    }
}
