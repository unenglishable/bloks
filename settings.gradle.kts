pluginManagement {
  repositories {
    // Prefer Fabric's Maven first to resolve Loom reliably
    maven("https://maven.fabricmc.net/")
    gradlePluginPortal()
    mavenCentral()
  }
}

rootProject.name = "bloks"

include(":mods:beautiful_day_counter")
