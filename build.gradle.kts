plugins {
  base
  alias(libs.plugins.spring.boot) apply false
}

val javaVersion = libs.versions.java.map(JavaLanguageVersion::of)

subprojects {
  pluginManager.withPlugin("java") {
    extensions.configure<JavaPluginExtension> {
      toolchain.languageVersion.set(javaVersion)
    }
    tasks.withType<Test>().configureEach { useJUnitPlatform() }
    tasks.withType<JavaCompile>().configureEach {
      options.encoding = "UTF-8"
      options.compilerArgs.addAll(listOf("-parameters", "-Xlint:all", "-Werror"))
    }
  }
}
