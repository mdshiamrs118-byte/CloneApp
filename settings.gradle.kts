pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement { repositories { google(); mavenCentral(); maven("https://jitpack.io") } }
rootProject.name = "MyCloner"
include(":app")

// ---- BlackBox engine: mirror the module list from the engine's own settings.gradle ----
val engineDir = File(rootDir, "BlackBox")
val engineSettings = File(engineDir, "settings.gradle")
val paths = linkedSetOf<String>()
if (engineSettings.exists()) {
    Regex("[\"'](:[^\"']+)[\"']").findAll(engineSettings.readText()).forEach { paths.add(it.groupValues[1]) }
}
if (paths.isEmpty()) {
    paths.addAll(listOf(
        ":Bcore", ":android-mirror",
        ":Bcore:black-fake", ":Bcore:black-hook",
        ":Bcore:pine-core", ":Bcore:pine-xposed", ":Bcore:pine-xposed-res"
    ))
}
paths.remove(":app")   // the engine's demo app is not needed; we have our own
// top-level modules first (so their folder is set before nested modules are created)
paths.filter { it.count { c -> c == ':' } == 1 }.forEach {
    include(it)
    project(it).projectDir = File(engineDir, it.removePrefix(":"))
}
paths.filter { it.count { c -> c == ':' } > 1 }.forEach { include(it) }
