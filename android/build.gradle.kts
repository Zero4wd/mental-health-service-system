// 根构建脚本：仅声明插件版本，不在此引入仓库（仓库统一在 settings.gradle.kts 配置中国源）
plugins {
    id("com.android.application") version "8.2.2" apply false
    id("org.jetbrains.kotlin.android") version "1.9.22" apply false
    id("com.google.devtools.ksp") version "1.9.22-1.0.17" apply false
}
