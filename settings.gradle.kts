import java.util.Locale

pluginManagement {
    repositories {
        gradlePluginPortal()
        maven("https://repo.papermc.io/repository/maven-public/")
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

if (!file(".git").exists()) {
    val errorText = """
        
        =====================[ ERROR ]=====================
         The Selenite project directory is not a properly cloned Git repository.
         
         In order to build Selenite from source you must clone
         the Selenite repository using Git, not download a code
         zip from GitHub.
         
         Built Selenite jars are available for download at
         https://github.com/MoonlightPowered/Selenite
         
         See https://github.com/MoonlightPowered/Selenite/blob/HEAD/CONTRIBUTING.md
         for further information on building and modifying Selenite.
        ===================================================
    """.trimIndent()
    error(errorText)
}

rootProject.name = "selenite"
for (name in listOf("selenite-api", "selenite-server")) {
    val projName = name.lowercase(Locale.ENGLISH)
    include(projName)
    findProject(":$projName")!!.projectDir = file(name)
}

gradle.lifecycle.beforeProject {
    val mcVersion = providers.gradleProperty("mcVersion").get().trim()
    val versionChannel = providers.gradleProperty("channel").get().trim()
    val buildNumber = providers.environmentVariable("BUILD_NUMBER").orNull?.trim()?.toInt()
    val versionString = if (buildNumber == null) {
        "$mcVersion.local-SNAPSHOT"
    } else {
        "$mcVersion.build.$buildNumber-${versionChannel.lowercase()}"
    }
    version = versionString
}
