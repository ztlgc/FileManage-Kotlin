# 文件管理器 Android 应用

基于 Kotlin + Jetpack Compose 开发的文件管理器应用，支持文件扫描、筛选、排序和批量删除功能。

## 功能特性

### 主页功能
- ✅ 文件列表展示（支持多种文件类型）
- ✅ 文件搜索
- ✅ **自定义大小筛选（支持输入数值和单位 K/M，大于/小于模式）**
- ✅ 多种排序方式（按名称、大小、时间，升序/降序）
- ✅ 批量选择模式
- ✅ 批量删除功能
- ✅ 文件信息展示（大小、修改日期）
- ✅ 浮动按钮选择文件夹

### 设置功能
- ✅ 存储权限管理
- ✅ 扫描设置
- ✅ 关于信息

## 技术栈

- **语言**: Kotlin
- **UI框架**: Jetpack Compose + Material Design 3
- **架构**: MVVM (ViewModel + Composable)
- **依赖**:
  - `androidx.lifecycle:lifecycle-viewmodel-compose` - ViewModel 支持
  - `androidx.compose.material:material-icons-extended` - Material Icons

## 项目结构

```
app/src/main/java/com/example/filemanage/
├── MainActivity.kt                 # 主 Activity
├── data/
│   ├── FileItem.kt                # 文件项数据模型
│   └── SortOption.kt              # 排序和筛选选项
├── viewmodel/
│   └── FileManagerViewModel.kt    # 文件管理 ViewModel
├── ui/
│   ├── components/
│   │   └── FileItemRow.kt         # 文件项组件
│   ├── screens/
│   │   ├── HomeScreen.kt          # 主页界面
│   │   └── SettingsScreen.kt      # 设置界面
│   └── theme/
│       ├── Color.kt                # 颜色定义
│       ├── Theme.kt                # 主题配置
│       └── Type.kt                 # 字体配置
```

## 权限说明

应用需要以下权限：

```xml
<!-- Android 10 及以下 -->
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />

<!-- Android 11+ -->
<uses-permission android:name="android.permission.MANAGE_EXTERNAL_STORAGE" />
```

对于 Android 11 及以上版本，需要引导用户到系统设置页面授予"所有文件访问权限"。

## 使用说明

### 1. 首次使用
1. 打开应用后，先进入设置页面
2. 点击"申请存储权限"，授予必要的权限
3. 返回主页，点击浮动按钮选择要扫描的文件夹

### 2. 文件管理
1. 使用搜索框快速查找文件
2. **点击"筛选"按钮，选择"大于/小于指定大小"，输入数值进行精确筛选**
3. 点击排序按钮选择排序方式
4. 点击右上角的批量选择图标进入选择模式
5. 选择文件后，点击底部的删除按钮

### 3. 批量删除
1. 进入批量选择模式
2. 勾选要删除的文件
3. 可使用"全选"快速选择所有文件
4. 点击"删除"按钮，确认后即可删除

## 编译和运行

### 环境要求
- Android Studio Hedgehog | 2023.1.1 或更高版本
- Kotlin 1.9+
- Gradle 8.0+
- 最低 Android SDK: 35
- 目标 Android SDK: 36

### 构建步骤
1. 使用 Android Studio 打开项目
2. 等待 Gradle 同步完成
3. 连接 Android 设备或启动模拟器
4. 点击 Run 按钮或按 `Shift+F10`

## 设计特点

### 颜色方案 (SD Maid SE 风格)
- **主色 (亮色)**: #2F6A43 (深绿色)
- **主色 (暗色)**: #96D5A6 (浅绿色)
- **背景色 (亮色)**: #F6FBF3 (浅绿白)
- **背景色 (暗色)**: #101510 (深绿黑)

### 文件类型图标颜色
- 视频: 紫色 (#A855F7)
- 图片: 绿色 (#22C55E)
- 文档: 蓝色 (#3B82F6)
- 音频: 橙色 (#F97316)
- PDF: 红色 (#EF4444)
- 压缩包: 琥珀色 (#F59E0B)
- APK: 主题绿色 (#2F6A43)

## 待实现功能

- [ ] 文件夹导航（进入子文件夹）
- [ ] 文件详情查看
- [ ] 文件分享功能
- [ ] 文件重命名
- [ ] 文件移动/复制
- [ ] 多文件夹快速切换
- [ ] 扫描进度显示
- [ ] 文件操作历史记录
- [ ] 回收站功能

## 已知问题

1. 当前版本暂不支持文件夹导航
2. 删除操作不可撤销
3. 大文件夹扫描可能耗时较长

## 许可证

MIT License

## 贡献

欢迎提交 Issue 和 Pull Request！
