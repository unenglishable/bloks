plugins {
  // Version via libs.versions.toml
  alias(libs.plugins.spotless) apply false
  alias(libs.plugins.spotbugs) apply false
}

group = "dev.bloks"
version = "0.1.0-SNAPSHOT"

allprojects {
  repositories {
    mavenCentral()
    maven("https://maven.fabricmc.net/")
    // TerraformersMC (Mod Menu)
    maven("https://maven.terraformersmc.com/releases/")
  }
}

subprojects {
  // Ensure Java toolchain is consistent for Loom
  extensions.findByType(org.gradle.jvm.toolchain.JavaToolchainService::class.java)
  tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
  }

  // Lint + formatting + static analysis
  apply(plugin = "checkstyle")
  apply(plugin = "com.diffplug.spotless")
  apply(plugin = "com.github.spotbugs")

  configure<CheckstyleExtension> {
    // 11.x is the last Checkstyle line that runs on Java 17 (12+ needs Java 21), and this branch
    // compiles for Java 17 (Minecraft 1.20.1).
    toolVersion = "11.1.0"
    // Use the repo-root config for all modules instead of per-module paths
    configDirectory.set(rootProject.file("config/checkstyle"))
    isShowViolations = true
  }

  extensions.configure<com.diffplug.gradle.spotless.SpotlessExtension>("spotless") {
    java {
      target("**/*.java")
      googleJavaFormat()
      trimTrailingWhitespace()
      endWithNewline()
    }
  }

  tasks.withType<com.github.spotbugs.snom.SpotBugsTask>().configureEach {
    // Prefer SARIF for CI (GitHub code scanning) and aggregate at root build dir
    val sarifTarget =
        rootProject.layout.projectDirectory.file(
          "build/reports/spotbugs/${project.name}-${name}.sarif"
        )
    reports.configureEach {
      val isSarif = name.equals("sarif", ignoreCase = true)
      required.set(isSarif)
      if (isSarif) {
        outputLocation.set(sarifTarget)
      }
    }
  }
}
