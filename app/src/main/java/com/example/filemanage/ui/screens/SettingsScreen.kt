package com.example.filemanage.ui.screens

import android.Manifest
 
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.filemanage.viewmodel.FileManagerViewModel
import com.example.filemanage.utils.PathUtils
import com.example.filemanage.ui.theme.Success
import android.content.Intent

/**
 * 设置页面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val fmViewModel: FileManagerViewModel = viewModel()
    var hasStoragePermission by remember { mutableStateOf(checkStoragePermission()) }
    var isDarkMode by remember { mutableStateOf(true) }

    // 权限请求启动器
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasStoragePermission = permissions.values.all { it }
    }

    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        uri?.let {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(it, flags)
            fmViewModel.scanFilesFromTreeUri(context, it)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("设置") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 存储权限部分
            item {
                SettingsSection(title = "存储权限") {
                    // 权限状态
                    SettingsItem(
                        icon = Icons.Default.VerifiedUser,
                        iconTint = if (hasStoragePermission) Success else MaterialTheme.colorScheme.error,
                        title = "存储权限状态",
                        subtitle = if (hasStoragePermission) "已授权" else "未授权",
                        onClick = {}
                    )
                    HorizontalDivider()
                    
                    // 申请权限按钮
                    SettingsItem(
                        icon = Icons.Default.LockOpen,
                        title = "申请存储权限",
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                if (!Environment.isExternalStorageManager()) {
                                    val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                                    intent.data = Uri.parse("package:${context.packageName}")
                                    context.startActivity(intent)
                                }
                            } else {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.READ_EXTERNAL_STORAGE,
                                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                                    )
                                )
                            }
                        }
                    )
                }
            }

            // 扫描设置部分
            item {
                SettingsSection(title = "扫描设置") {
                    SettingsItem(
                        icon = Icons.Default.FolderOpen,
                        title = "默认扫描路径",
                        subtitle = fmViewModel.currentPath,
                        onClick = { folderPicker.launch(null) }
                    )
                    HorizontalDivider()
                    
                    SettingsItem(
                        icon = Icons.Default.AccountTree,
                        title = "扫描深度",
                        subtitle = "所有子文件夹",
                        onClick = { /* TODO: 设置深度 */ }
                    )
                    HorizontalDivider()
                    
                    SettingsItem(
                        icon = Icons.Default.FilterAlt,
                        title = "包含文件类型",
                        onClick = { /* TODO: 选择类型 */ }
                    )
                    HorizontalDivider()
                    
                    SettingsItem(
                        icon = Icons.Default.Block,
                        title = "排除文件类型",
                        onClick = { /* TODO: 选择类型 */ }
                    )
                }
            }

            // 默认筛选和排序
            item {
                SettingsSection(title = "默认筛选和排序") {
                    SettingsItem(
                        icon = Icons.Default.Straighten,
                        title = "默认文件大小阈值",
                        subtitle = "10 MB",
                        onClick = { /* TODO: 设置阈值 */ }
                    )
                    HorizontalDivider()
                    
                    SettingsItem(
                        icon = Icons.Default.Sort,
                        title = "默认排序方式",
                        subtitle = "按时间降序",
                        onClick = { /* TODO: 选择排序 */ }
                    )
                }
            }

            // 应用设置部分
            item {
                SettingsSection(title = "应用设置") {
                    SettingsItemWithSwitch(
                        icon = Icons.Default.DarkMode,
                        title = "深色模式",
                        checked = isDarkMode,
                        onCheckedChange = { isDarkMode = it }
                    )
                    HorizontalDivider()
                    
                    SettingsItem(
                        icon = Icons.Default.Notifications,
                        title = "通知设置",
                        onClick = { /* TODO: 通知设置 */ }
                    )
                    HorizontalDivider()
                    
                    SettingsItem(
                        icon = Icons.Default.CleaningServices,
                        title = "清理缓存",
                        subtitle = "58 MB",
                        onClick = { /* TODO: 清理缓存 */ }
                    )
                }
            }

            // 关于部分
            item {
                SettingsSection(title = "关于") {
                    SettingsItem(
                        icon = Icons.Default.Update,
                        title = "检查更新",
                        subtitle = "v1.0.0",
                        onClick = { /* TODO: 检查更新 */ }
                    )
                    HorizontalDivider()
                    
                    SettingsItem(
                        icon = Icons.Default.Info,
                        title = "关于我们",
                        onClick = { /* TODO: 关于我们 */ }
                    )
                    HorizontalDivider()
                    
                    SettingsItem(
                        icon = Icons.Default.PrivacyTip,
                        title = "隐私政策",
                        onClick = { /* TODO: 隐私政策 */ }
                    )
                    HorizontalDivider()
                    
                    SettingsItem(
                        icon = Icons.Default.Gavel,
                        title = "服务条款",
                        onClick = { /* TODO: 服务条款 */ }
                    )
                }
            }
        }
    }
}

/**
 * 设置分组组件
 */
@Composable
fun SettingsSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        Surface(
            shape = RoundedCornerShape(12.dp),
            tonalElevation = 1.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                content()
            }
        }
    }
}

/**
 * 设置项组件
 */
@Composable
fun SettingsItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String? = null,
    iconTint: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = iconTint.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (subtitle == "已授权") Success else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * 带开关的设置项
 */
@Composable
fun SettingsItemWithSwitch(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(10.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
        }
        
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

/**
 * 检查存储权限
 */
private fun checkStoragePermission(): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        Environment.isExternalStorageManager()
    } else {
        // 对于 Android 10 及以下版本，需要检查具体权限
        true // 简化处理
    }
}
