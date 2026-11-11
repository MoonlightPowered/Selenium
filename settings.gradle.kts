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
         The Selenium project directory is not a properly cloned Git repository.
         
         In order to build Selenium from source you must clone
         the Selenium repository using Git, not download a code
         zip from GitHub.
         
         Built Selenium jars are available for download at
         https://github.com/MoonlightPowered/Selenium
         
         See https://github.com/MoonlightPowered/Selenium/blob/HEAD/CONTRIBUTING.md
         for further information on building and modifying Selenium.
        ===================================================
    """.trimIndent()
    error(errorText)
}

rootProject.name = "selenium"
for (name in listOf("selenium-api", "selenium-server")) {
    val projName = name.lowercase(Locale.ENGLISH)
    include(projName)
    findProject(":$projName")!!.projectDir = file(name)
}

// Selenium start - Test plugin, enabled by creating test-plugin.settings.gradle.kts
fun optionalInclude(name: String, op: (ProjectDescriptor.() -> Unit)? = null) {
    val settingsFile = file("$name.settings.gradle.kts")
    if (settingsFile.exists()) {
        apply(from = settingsFile)
        findProject(":$name")?.let { op?.invoke(it) }
    } else {
        settingsFile.writeText(
            """
            // Uncomment to enable the '$name' project
            // include(":$name")
            """.trimIndent()
        )
    }
}

optionalInclude("test-plugin")
// Selenium end - Test plugin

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
