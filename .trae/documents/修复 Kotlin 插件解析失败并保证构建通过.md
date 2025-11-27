# 问题概述

* 构建错误显示 `org.jetbrains.kotlin.android:2.2.21` 插件无法解析，属于插件仓库解析失败（插件 Marker 工件未从仓库获取）。

* 插件与版本是有效的；常见根因是网络/代理阻断 Gradle Plugin Portal 或 Maven Central，或错误的自定义解析映射干扰插件解析。

# 解决方案（首选：标准插件 DSL）

1. 恢复默认插件解析：删除 `settings.gradle.kts` 中针对 `org.jetbrains.kotlin.*` 的 `resolutionStrategy` 映射，避免错误坐标覆盖。
2. 保留并确保 `pluginManagement.repositories` 包含：`google()`, `mavenCentral()`, `gradlePluginPortal()`。
3. 版本对齐：在 `gradle/libs.versions.toml` 设定 `kotlin = "2.2.21"`、`agp = "8.13.0"`，与当前 `Gradle 8.13` 兼容。
4. 使用版本目录别名：

   * 根 `build.gradle.kts`：`plugins { alias(libs.plugins.kotlin.android) apply false; alias(libs.plugins.kotlin.compose) apply false; alias(libs.plugins.android.application) apply false }`

   * `app/build.gradle.kts`：`plugins { alias(libs.plugins.android.application); alias(libs.plugins.kotlin.android); alias(libs.plugins.kotlin.compose) }`
5. 验证：`./gradlew --refresh-dependencies :app:tasks -q`，随后 `:app:assembleDebug`。

# 备选方案（网络受限时的绕行）

1. 在根 `build.gradle.kts` 添加 `buildscript`：

   * `repositories { mavenCentral(); maven { url = uri("https://plugins.gradle.org/m2") }; maven { url = uri("https://maven.pkg.jetbrains.space/kotlin/p/kotlin/releases") } }`

   * `dependencies { classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.2.21"); classpath("org.jetbrains.kotlin.plugin.compose:org.jetbrains.kotlin.plugin.compose.gradle.plugin:2.2.21") }`
2. 在 `app/build.gradle.kts` 应用插件 `id("org.jetbrains.kotlin.android")` 与 `id("org.jetbrains.kotlin.plugin.compose")`（不带版本，由 classpath 提供）。
3. 验证：`./gradlew --refresh-dependencies :app:tasks -q`，若成功再执行构建。

# 网络与代理建议（如仍失败）

* 在 `gradle.properties` 配置代理：`systemProp.http.proxyHost`、`systemProp.http.proxyPort`、`systemProp.https.proxyHost`、`systemProp.https.proxyPort`，若需认证再配 `systemProp.http.proxyUser/Password`。

* 确认可访问：`https://plugins.gradle.org/m2/`、`https://repo1.maven.org/maven2/`、`https://maven.pkg.jetbrains.space/kotlin/p/kotlin/releases/`。

# 版本回退策略（最后手段）

* 若 `2.2.21` 被网络阻断，可暂时回退到 `kotlin = "2.0.21"`，并匹配 `org.jetbrains.kotlin.plugin.compose = 2.0.21`，随后在网络恢复后再升级。

# 验证步骤

* 运行：`./gradlew --refresh-dependencies :app:tasks -q` 检查任务枚举成功。

* 构建：`./gradlew :app:assembleDebug`。

* 如失败，使用：`--info` 或 `--stacktrace` 查看具体仓库访问错误并据此调整代理或镜像。

