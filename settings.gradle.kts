val useMavenMirrors = providers.gradleProperty("useMavenMirrors").orNull == "true" ||
    System.getenv("EEM_USE_MAVEN_MIRRORS") == "true"

pluginManagement {
    repositories {
        val mirrorsEnabled = providers.gradleProperty("useMavenMirrors").orNull == "true" ||
            System.getenv("EEM_USE_MAVEN_MIRRORS") == "true"
        google()
        if (mirrorsEnabled) {
            maven(url = "https://mirrors.cloud.tencent.com/nexus/repository/maven-public/")
            maven(url = "https://repo.huaweicloud.com/repository/maven/")
            gradlePluginPortal()
        } else {
            mavenCentral()
            gradlePluginPortal()
        }
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        if (useMavenMirrors) {
            maven(url = "https://mirrors.cloud.tencent.com/nexus/repository/maven-public/")
            maven(url = "https://repo.huaweicloud.com/repository/maven/")
        } else {
            mavenCentral()
        }
    }
}

rootProject.name = "EEMHaber"
include(":app")
