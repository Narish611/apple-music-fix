// 部分环境 Java 直连外网会被拦，必须走环境 https_proxy 代理（凭据只从环境读，不落盘）
System.getenv("https_proxy")?.let { proxy ->
    val uri = java.net.URI(proxy)
    for (scheme in listOf("https", "http")) {
        System.setProperty("$scheme.proxyHost", uri.host)
        System.setProperty("$scheme.proxyPort", uri.port.toString())
        uri.userInfo?.split(":", limit = 2)?.let { parts ->
            System.setProperty("$scheme.proxyUser", parts[0])
            if (parts.size > 1) System.setProperty("$scheme.proxyPassword", parts[1])
        }
        System.setProperty("$scheme.nonProxyHosts", "localhost")
    }
    System.setProperty("jdk.http.auth.tunneling.disabledSchemes", "")
    System.setProperty("java.net.preferIPv6Addresses", "true")
}

pluginManagement {
    repositories {
        // 本地镜像代理（build-gradle.sh 启动时设置），解决部分环境 Gradle 直连仓库失败的问题
        val proxy = System.getenv("AMFIX_MAVEN_PROXY")
        if (!proxy.isNullOrEmpty()) {
            maven("$proxy/gradle-plugin")
            maven("$proxy/google")
            maven("$proxy/central")
        }
        maven("https://maven.aliyun.com/repository/gradle-plugin")
        maven("https://maven.aliyun.com/repository/google")
        maven("https://maven.aliyun.com/repository/central")
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        val proxy = System.getenv("AMFIX_MAVEN_PROXY")
        if (!proxy.isNullOrEmpty()) {
            maven("$proxy/google")
            maven("$proxy/central")
        }
        maven("https://maven.aliyun.com/repository/google")
        maven("https://maven.aliyun.com/repository/central")
        google()
        mavenCentral()
    }
}

rootProject.name = "AMFix"
include(":app")
