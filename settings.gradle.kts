pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement { repositories { google(); mavenCentral(); maven("https://jitpack.io") } }
rootProject.name = "MyCloner"
include(":app")
// Engine: git submodule of https://github.com/FBlackBox/BlackBox  (module folder "Bcore")
include(":Bcore")
project(":Bcore").projectDir = file("BlackBox/Bcore")
