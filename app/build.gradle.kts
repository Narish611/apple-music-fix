plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.narish61.amefix"
    // Miuix 0.9.5 要求 compileSdk 37（minor 2）；target 保持 36 不改变现有行为。
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }
    buildToolsVersion = "37.0.0"

    defaultConfig {
        applicationId = "com.narish61.amefix"
        minSdk = 26
        targetSdk = 36
        versionCode = 27010104
        versionName = "4.0.0"
    }

    signingConfigs {
        create("release") {
            storeFile = file("../dsh.keystore")
            storePassword = System.getenv("AMFIX_KS_PASS")
            keyAlias = "dsh"
            keyPassword = System.getenv("AMFIX_KS_PASS")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
        }
        debug {
            // 调试包也用正式签名，方便直接覆盖安装验证。
            signingConfig = signingConfigs.getByName("release")
        }
    }

    // 沿用原有目录结构：Java 源码在 ../../src，资源在 ../../res，assets 在 ../../assets；
    // Kotlin（Miuix 界面）在 app/src/main/kotlin。
    sourceSets {
        getByName("main") {
            manifest.srcFile("../AndroidManifest.xml")
            java.directories.addAll(listOf("../src", "src/main/kotlin"))
            kotlin.directories.add("src/main/kotlin")
            res.directories.add("../res")
            assets.directories.add("../assets")
        }
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }

    packaging {
        resources {
            excludes += setOf(
                "META-INF/DEPENDENCIES",
                "META-INF/LICENSE*",
                "META-INF/NOTICE*",
                "META-INF/*.kotlin_module",
            )
        }
    }
}

dependencies {
    // 现有 Java UI 依赖（版本与旧 libs/ 里的一致，改走 Maven 拉取）
    implementation("androidx.core:core:1.3.2")
    implementation("androidx.recyclerview:recyclerview:1.2.1")
    implementation("androidx.viewpager2:viewpager2:1.1.0")

    // Compose + Miuix 界面
    implementation(platform("androidx.compose:compose-bom:2026.12.00"))
    implementation("androidx.activity:activity-compose:1.13.1")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.ui:ui")
    implementation("top.yukonga.miuix.kmp:miuix-ui:0.9.5-rc08")
    implementation("top.yukonga.miuix.kmp:miuix-preference:0.9.5-rc08")
    implementation("top.yukonga.miuix.kmp:miuix-glass:0.9.5-rc08")
    implementation("top.yukonga.miuix.kmp:miuix-icons-symbol:0.9.5-rc08")

    // Kyant0 AndroidLiquidGlass：OS4 模式液态玻璃底栏（折射/色散/高光）
    implementation("io.github.kyant0:backdrop:2.0.2")

    // Xposed API 只参与编译，运行时由 LSPosed 提供
    compileOnly(files("../xposed-api.jar"))
}
