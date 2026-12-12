import org.gradle.api.artifacts.VersionCatalogsExtension

plugins {
  alias(libs.plugins.fabric.loom)
}

loom {
  // Ensure src/client/java is compiled and on the classpath for runClient
  splitEnvironmentSourceSets()
  mixin { useLegacyMixinAp.set(true) }
}

java {
  toolchain.languageVersion.set(JavaLanguageVersion.of(17))
  withSourcesJar()
}

dependencies {
  minecraft(libs.minecraft)
  mappings(loom.officialMojangMappings())
  modImplementation(libs.fabric.loader)
  modImplementation(libs.fabric.api)
  // Optional integration with Mod Menu for config UI
  modCompileOnly(libs.modmenu)
  modRuntimeOnly(libs.modmenu)
  // SpotBugs annotations for targeted suppressions
  compileOnly(libs.spotbugsAnnotations)
  testImplementation("org.junit.jupiter:junit-jupiter:5.10.2")
  testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:5.10.2")
  testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.10.2")
}

val vc = extensions.getByType<VersionCatalogsExtension>().named("libs")

// gradle.properties holds plain semver (semantic-release rewrites it). Append the Minecraft version
// as SemVer build metadata, e.g. 1.0.0+26.3, so the jar name, fabric.mod.json and the published
// version all say which Minecraft release the build targets.
version = "${project.version}+${vc.findVersion("minecraft").get().requiredVersion}"

tasks.processResources {
  val props = mapOf(
    "version" to project.version.toString(),
    // Floors, not the compile versions: players on older loaders/Fabric API must still load the mod.
    "fabric_loader" to vc.findVersion("fabric_loader_floor").get().requiredVersion,
    "fabric_api" to vc.findVersion("fabric_api_floor").get().requiredVersion,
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
