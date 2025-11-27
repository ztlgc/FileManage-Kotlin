package com.example.filemanage.ui.screens

import androidx.compose.foundation.layout.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.filemanage.data.SizeFilter
import com.example.filemanage.data.SortOption
import com.example.filemanage.ui.components.FileItemRow
import com.example.filemanage.viewmodel.FileManagerViewModel
import com.example.filemanage.utils.PathUtils
import androidx.documentfile.provider.DocumentFile
import androidx.activity.compose.BackHandler
import android.content.Intent
import android.net.Uri
import java.io.File

/**
 * 主页 - 文件管理界面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: FileManagerViewModel = viewModel(),
    onNavigateToSettings: () -> Unit = {}
) {
    val context = LocalContext.current
    var showSortMenu by remember { mutableStateOf(false) }
    var showFilterMenu by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showCustomFilterDialog by remember { mutableStateOf(false) }
    var customFilterType by remember { mutableStateOf("greater") } // "greater" or "less"
    var customSizeValue by remember { mutableStateOf("") }
    var customSizeUnit by remember { mutableStateOf("M") } // "K" or "M"

    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        uri?.let {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(it, flags)
            viewModel.scanFilesFromTreeUri(context, it)
        }
    }

    LaunchedEffect(Unit) {
        // 首次加载时扫描文件
        viewModel.scanFiles()
    }

    // 处理系统返回键
    BackHandler(enabled = viewModel.currentPath != "/storage/emulated/0") {
        viewModel.navigateUp()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "文件管理器",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = viewModel.currentPath,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    if (viewModel.currentPath != "/storage/emulated/0") {
                        IconButton(onClick = { viewModel.navigateUp() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                        }
                    } else {
                        IconButton(onClick = onNavigateToSettings) {
                            Icon(Icons.Default.Settings, contentDescription = "设置")
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleSelectionMode() }) {
                        Icon(
                            imageVector = if (viewModel.isSelectionMode) 
                                Icons.Default.Close 
                            else 
                                Icons.Default.Checklist,
                            contentDescription = "批量选择"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            if (!viewModel.isSelectionMode) {
                FloatingActionButton(
                    onClick = { folderPicker.launch(null) },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = "选择文件夹"
                    )
                }
            }
        },
        bottomBar = {
            if (viewModel.isSelectionMode) {
                BottomAppBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 3.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Checkbox(
                                checked = viewModel.selectedFiles.size == viewModel.fileItems.size && viewModel.fileItems.isNotEmpty(),
                                onCheckedChange = { viewModel.toggleSelectAll() }
                            )
                            Text("全选")
                            Text(
                                text = "(已选择 ${viewModel.selectedFiles.size} 项)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        
                        Button(
                            onClick = { showDeleteDialog = true },
                            enabled = viewModel.selectedFiles.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("删除")
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // 搜索栏和筛选按钮
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 搜索框
                OutlinedTextField(
                    value = viewModel.searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("搜索文件") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null)
                    },
                    trailingIcon = {
                        if (viewModel.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "清除")
                            }
                        }
                    },
                    shape = RoundedCornerShape(28.dp),
                    singleLine = true
                )

                // 筛选和排序按钮
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // 筛选
                    Box {
                        FilterChip(
                            selected = viewModel.sizeFilter != SizeFilter.ALL,
                            onClick = { showFilterMenu = true },
                            label = { 
                                Text(
                                    if (viewModel.sizeFilter == SizeFilter.ALL) 
                                        "筛选" 
                                    else 
                                        "筛选：${viewModel.sizeFilter.displayName}"
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.FilterList,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                        
                        DropdownMenu(
                            expanded = showFilterMenu,
                            onDismissRequest = { showFilterMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("全部文件") },
                                onClick = {
                                    viewModel.updateSizeFilter(SizeFilter.ALL)
                                    showFilterMenu = false
                                },
                                leadingIcon = {
                                    if (viewModel.sizeFilter == SizeFilter.ALL) {
                                        Icon(Icons.Default.Check, contentDescription = null)
                                    }
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("大于指定大小...") },
                                onClick = {
                                    customFilterType = "greater"
                                    customSizeValue = ""
                                    customSizeUnit = "M"
                                    showFilterMenu = false
                                    showCustomFilterDialog = true
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.ArrowUpward, contentDescription = null)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("小于指定大小...") },
                                onClick = {
                                    customFilterType = "less"
                                    customSizeValue = ""
                                    customSizeUnit = "M"
                                    showFilterMenu = false
                                    showCustomFilterDialog = true
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.ArrowDownward, contentDescription = null)
                                }
                            )
                        }
                    }

                    // 排序
                    Box {
                        FilterChip(
                            selected = true,
                            onClick = { showSortMenu = true },
                            label = { Text("排序：" + viewModel.sortOption.displayName) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Sort,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )

                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false }
                        ) {
                            SortOption.values().forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option.displayName) },
                                    onClick = {
                                        viewModel.updateSortOption(option)
                                        showSortMenu = false
                                    },
                                    leadingIcon = {
                                        if (viewModel.sortOption == option) {
                                            Icon(Icons.Default.Check, contentDescription = null)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                // 文件统计
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "共 ${viewModel.fileItems.size} 个文件",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "总计 ${viewModel.getTotalSize()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 文件列表
            when {
                viewModel.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                viewModel.errorMessage != null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = viewModel.errorMessage ?: "",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
                viewModel.fileItems.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "没有找到文件",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = viewModel.fileItems,
                            key = { it.path }
                        ) { fileItem ->
                            FileItemRow(
                                fileItem = fileItem,
                                isSelected = viewModel.selectedFiles.contains(fileItem.path),
                                isSelectionMode = viewModel.isSelectionMode,
                                onItemClick = {
                                    if (viewModel.isSelectionMode) {
                                        viewModel.toggleFileSelection(fileItem.path)
                                    } else {
                                        if (fileItem.isDirectory) {
                                            viewModel.scanFiles(fileItem.path)
                                        } else {
                                            // 尝试打开文件
                                            try {
                                                val intent = Intent(Intent.ACTION_VIEW)
                                                val uri = androidx.core.content.FileProvider.getUriForFile(
                                                    context,
                                                    "${context.packageName}.provider",
                                                    File(fileItem.path)
                                                )
                                                intent.setDataAndType(uri, context.contentResolver.getType(uri))
                                                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                context.startActivity(intent)
                                            } catch (e: Exception) {
                                                // 忽略打开失败
                                            }
                                        }
                                    }
                                },
                                onMoreClick = {
                                    // TODO: 显示文件操作菜单
                                }
                            )
                            HorizontalDivider()
                        }
                    }
                }
            }
        }

        

        

        // 删除确认对话框
        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("确认删除") },
                text = { Text("确定要删除选中的 ${viewModel.selectedFiles.size} 个文件吗？此操作不可撤销。") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.deleteSelectedFiles(context)
                            showDeleteDialog = false
                        }
                    ) {
                        Text("删除")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("取消")
                    }
                }
            )
        }
        
        // 自定义大小筛选对话框
        if (showCustomFilterDialog) {
            AlertDialog(
                onDismissRequest = { showCustomFilterDialog = false },
                title = { Text(if (customFilterType == "greater") "大于指定大小" else "小于指定大小") },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text("请输入文件大小：")
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = customSizeValue,
                                onValueChange = { 
                                    // 只允许输入数字和小数点
                                    if (it.isEmpty() || it.matches(Regex("^\\d*\\.?\\d*$"))) {
                                        customSizeValue = it
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                label = { Text("大小") },
                                singleLine = true,
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal
                                )
                            )
                            
                            // 单位选择
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = customSizeUnit == "K",
                                        onClick = { customSizeUnit = "K" }
                                    )
                                    Text("KB")
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = customSizeUnit == "M",
                                        onClick = { customSizeUnit = "M" }
                                    )
                                    Text("MB")
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val sizeValue = customSizeValue.toDoubleOrNull()
                            if (sizeValue != null && sizeValue > 0) {
                                val sizeInBytes = when (customSizeUnit) {
                                    "K" -> (sizeValue * 1024).toLong()
                                    "M" -> (sizeValue * 1024 * 1024).toLong()
                                    else -> 0L
                                }
                                val displayText = "$customSizeValue $customSizeUnit" + "B"
                                
                                val filter = if (customFilterType == "greater") {
                                    SizeFilter.greaterThan(sizeInBytes, displayText)
                                } else {
                                    SizeFilter.lessThan(sizeInBytes, displayText)
                                }
                                
                                viewModel.updateSizeFilter(filter)
                                showCustomFilterDialog = false
                            }
                        },
                        enabled = customSizeValue.toDoubleOrNull()?.let { it > 0 } == true
                    ) {
                        Text("确定")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCustomFilterDialog = false }) {
                        Text("取消")
                    }
                }
            )
        }
    }
}
