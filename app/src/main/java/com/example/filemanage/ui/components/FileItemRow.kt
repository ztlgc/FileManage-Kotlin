package com.example.filemanage.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.filemanage.data.FileItem
import com.example.filemanage.data.FileType
import com.example.filemanage.ui.theme.*

/**
 * 获取文件图标
 */
@Composable
fun getFileIcon(fileType: FileType): ImageVector {
    return when (fileType) {
        FileType.FOLDER -> Icons.Default.Folder
        FileType.VIDEO -> Icons.Default.PlayArrow
        FileType.IMAGE -> Icons.Default.Image
        FileType.DOCUMENT -> Icons.Default.Description
        FileType.AUDIO -> Icons.Default.MusicNote
        FileType.PDF -> Icons.Default.PictureAsPdf
        FileType.ARCHIVE -> Icons.Default.FolderZip
        FileType.APK -> Icons.Default.Android
        FileType.OTHER -> Icons.Default.InsertDriveFile
    }
}

/**
 * 获取文件图标颜色
 */
@Composable
fun getFileIconColor(fileType: FileType): Color {
    return when (fileType) {
        FileType.FOLDER -> MaterialTheme.colorScheme.primary
        FileType.VIDEO -> FileTypeVideo
        FileType.IMAGE -> FileTypeImage
        FileType.DOCUMENT -> FileTypeDocument
        FileType.AUDIO -> FileTypeAudio
        FileType.PDF -> FileTypePdf
        FileType.ARCHIVE -> FileTypeArchive
        FileType.APK -> FileTypeApk
        FileType.OTHER -> MaterialTheme.colorScheme.onSurfaceVariant
    }
}

/**
 * 文件项组件
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileItemRow(
    fileItem: FileItem,
    isSelected: Boolean = false,
    isSelectionMode: Boolean = false,
    onItemClick: () -> Unit,
    onItemLongClick: () -> Unit = {},
    onMoreClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onItemClick,
        modifier = modifier.fillMaxWidth(),
        color = if (isSelected) 
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
        else 
            Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 复选框（选择模式下显示）
            if (isSelectionMode) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = { onItemClick() }
                )
            }
            
            // 文件图标
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = getFileIconColor(fileItem.fileType).copy(alpha = 0.1f),
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = getFileIcon(fileItem.fileType),
                    contentDescription = null,
                    tint = getFileIconColor(fileItem.fileType),
                    modifier = Modifier.size(24.dp)
                )
            }
            
            // 文件信息
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = fileItem.name,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = if (fileItem.isDirectory) 
                        fileItem.getFormattedDate()
                    else 
                        "${fileItem.getFormattedSize()} · ${fileItem.getFormattedDate()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            // 更多按钮
            if (!isSelectionMode) {
                IconButton(onClick = onMoreClick) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "更多选项",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
