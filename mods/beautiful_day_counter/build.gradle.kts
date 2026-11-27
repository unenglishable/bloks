import org.gradle.api.artifacts.VersionCatalogsExtension

plugins {
  alias(libs.plugins.fabric.loom)
}

loom {
  // Ensure src/client/java is compiled and on the classpath for runClient
  splitEnvironmentSourceSets()
}

java {
  toolchain.languageVersion.set(JavaLanguageVersion.of(25))
  withSourcesJar()
}

dependencies {
  minecraft(libs.minecraft)
  implementation(libs.fabric.loader)
  implementation(libs.fabric.api)
  // Optional integration with Mod Menu for config UI
  compileOnly(libs.modmenu)
  runtimeOnly(libs.modmenu)
  // SpotBugs annotations for targeted suppressions
  compileOnly(libs.spotbugsAnnotations)
  testImplementation("org.junit.jupiter:junit-jupiter:5.10.2")
  testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:5.10.2")
  testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.10.2")
}

// Loom restricts org.lwjgl to Maven Central, but Minecraft 26.3 requests Mojang's custom
// lwjgl-freetype "-mojang" build, which only lives on libraries.minecraft.net. Fall back to the
// upstream release of the same LWJGL version so the dependency resolves.
configurations.configureEach {
  resolutionStrategy.eachDependency {
    if (requested.group == "org.lwjgl" && requested.version?.contains("-mojang") == true) {
      useVersion(requested.version!!.substringBefore("-mojang"))
      because("Mojang-patched LWJGL builds are not on Maven Central")
    }
  }
}

val vc = extensions.getByType<VersionCatalogsExtension>().named("libs")

// gradle.properties holds plain semver (semantic-release rewrites it). Append the Minecraft version
// as SemVer build metadata, e.g. 1.0.0+26.3, so the jar name, fabric.mod.json and the published
// version all say which Minecraft release the build targets.
version = "${project.version}+${vc.findVersion("minecraft").get().requiredVersion}"

tasks.processResources {
  val props = mapOf(
    "version" to project.version.toString(),
    "fabric_loader" to vc.findVersion("fabric_loader").get().requiredVersion,
    "fabric_api" to vc.findVersion("fabric_api").get().requiredVersion,
    "minecraft" to vc.findVersion("minecraft").get().requiredVersion
  )
  inputs.properties(props)
  filesMatching("fabric.mod.json") {
    expand(props)
  }
}

// Configure archives base name for nicer artifact name
base {
  archivesName.set("beautiful_day_counter")
}

tasks.test {
  useJUnitPlatform()
}
