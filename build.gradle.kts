// AMFix 根工程：Gradle 构建（Miuix 界面引入后），旧的手工编译脚本 build.sh/build-linux.sh 保留不用。
plugins {
    id("com.android.application") version "9.5.3" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.5.0" apply false
}
