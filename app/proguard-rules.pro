# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# 保留行号信息以便调试堆栈跟踪
-keepattributes SourceFile,LineNumberTable

# Compose 相关规则
-keep class androidx.compose.ui.** { *; }
-keep class androidx.compose.runtime.** { *; }
-keep class androidx.compose.material.** { *; }
-keep class androidx.compose.material3.** { *; }

# 保留 Kotlin 元数据
-keep class kotlin.Metadata { *; }

# 保留 ViewModel
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}

# 如果使用了 GSON 或其他序列化库，通常需要添加规则
# -keepattributes Signature
# -keepattributes *Annotation*
# -keep class com.example.filemanage.data.** { *; }