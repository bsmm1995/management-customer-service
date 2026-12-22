import org.openapitools.generator.gradle.plugin.tasks.GenerateTask
import org.springframework.boot.gradle.plugin.SpringBootPlugin

plugins {
  java
  jacoco
  alias(libs.plugins.spring.boot)
  alias(libs.plugins.openapi.generator)
}

group = "com.managementcustomerservice"
version = "1.0.0"
val pit = configurations.create("pit")

dependencies {
  implementation(platform(SpringBootPlugin.BOM_COORDINATES))
  listOf(
    "webmvc", "security", "validation", "data-jpa", "liquibase", "mail", "security-oauth2-resource-server",
    "actuator", "opentelemetry"
  ).forEach {
    implementation("org.springframework.boot:spring-boot-starter-$it")
  }
  implementation("com.github.ben-manes.caffeine:caffeine")
  implementation(libs.bucket4j.core)
  implementation(libs.mapstruct)

  compileOnly("org.projectlombok:lombok")

  runtimeOnly("io.micrometer:micrometer-registry-prometheus")
  runtimeOnly("org.postgresql:postgresql")
  runtimeOnly("org.webjars:webjars-locator-lite")
  runtimeOnly(libs.swagger.ui)

  annotationProcessor(platform(SpringBootPlugin.BOM_COORDINATES))
  annotationProcessor("org.projectlombok:lombok")
  annotationProcessor(libs.lombok.mapstruct.binding)
  annotationProcessor(libs.mapstruct.processor)

  testImplementation("org.springframework.boot:spring-boot-starter-security-test")
  testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
  testImplementation("tools.jackson.dataformat:jackson-dataformat-yaml")
  testImplementation(libs.archunit.junit5)

  testRuntimeOnly("org.junit.platform:junit-platform-launcher")

  pit(libs.pitest.command.line)
  pit(libs.pitest.junit5.plugin)
}

val spec = rootProject.file("docs/openapi.yaml")
openApiGenerate {
  generatorName.set("spring")
  inputSpec.set(spec.absolutePath)
  cleanupOutput.set(true)
  outputDir.set(layout.buildDirectory.dir("api").get().asFile.path)
  apiPackage.set("$group.generated.api")
  modelPackage.set("$group.generated.model")
  modelNameSuffix.set("Dto")
  typeMappings.set(mapOf("OffsetDateTime" to "Instant"))
  importMappings.set(mapOf("java.time.OffsetDateTime" to "java.time.Instant"))
  configOptions.set(
    mapOf(
      "useSpringBoot4" to "true", "useJakartaEe" to "true",
      "interfaceOnly" to "true", "skipDefaultInterface" to "true", "useBeanValidation" to "true",
      "openApiNullable" to "false", "documentationProvider" to "none", "annotationLibrary" to "none",
      "hideGenerationTimestamp" to "true", "useTags" to "true"
    )
  )
}
tasks.register<GenerateTask>("angularClient") {
  group = "openapi tools"
  description = "Generates the Angular client from the OpenAPI contract."
  generatorName.set("typescript-angular")
  inputSpec.set(spec.absolutePath)
  outputDir.set(rootProject.file("Frontend/src/api").path)
  configOptions.set(mapOf("ngVersion" to libs.versions.angular.get(), "providedIn" to "root"))
}
val apiSources = tasks.register<Sync>("apiSources") {
  group = "openapi tools"
  description = "Copies the generated Spring contracts into the source set."
  dependsOn(tasks.openApiGenerate)
  from(layout.buildDirectory.dir("api/src/main/java"))
  into(layout.buildDirectory.dir("generated/contracts"))
  filter { it.replace("org.springframework.lang.Nullable", "org.jspecify.annotations.Nullable") }
}
sourceSets.main { java.srcDir(apiSources) }
tasks.compileJava {
  options.compilerArgs.addAll(
    listOf(
      "-Xlint:-processing",
      "-Amapstruct.defaultComponentModel=spring", "-Amapstruct.unmappedTargetPolicy=ERROR"
    )
  )
}
tasks.processResources { from(spec) { into("static") } }
tasks.test { useJUnitPlatform { excludeTags("postgres") } }
tasks.register<Test>("integrationTest") {
  group = LifecycleBasePlugin.VERIFICATION_GROUP
  description = "Runs the tests that need a PostgreSQL database."
  testClassesDirs = sourceSets.test.get().output.classesDirs
  classpath = sourceSets.test.get().runtimeClasspath
  useJUnitPlatform { includeTags("postgres") }
}
tasks.jacocoTestReport {
  dependsOn(tasks.test)
  mustRunAfter("integrationTest")
  executionData.setFrom(layout.buildDirectory.asFileTree.matching { include("jacoco/*.exec") })
  // OpenAPI and MapStruct write these classes, so their branches say nothing about the tests.
  classDirectories.setFrom(sourceSets.main.get().output.asFileTree.matching {
    exclude("**/generated/**", "**/*MapperImpl.class", "**/configuration/EnumConverterConfiguration*")
  })
  reports { xml.required.set(true) }
}
tasks.register<JavaExec>("pitest") {
  group = LifecycleBasePlugin.VERIFICATION_GROUP
  description = "Runs mutation tests on the domain rules."
  dependsOn(tasks.testClasses)
  val projectClasspath = sourceSets.test.get().runtimeClasspath
  val classpathFile = layout.buildDirectory.file("tmp/pitest/classpath.txt").get().asFile
  classpath = pit
  // Windows limits the command length, so PIT reads the project classpath from a file.
  doFirst {
    classpathFile.parentFile.mkdirs()
    classpathFile.writeText((pit + projectClasspath).joinToString("\n"))
  }
  mainClass.set("org.pitest.mutationtest.commandline.MutationCoverageReport")
  args(
    "--classPathFile", classpathFile.path, "--targetClasses", "com.managementcustomerservice.*.domain.*",
    "--excludedClasses", "*Test", "--targetTests", "com.managementcustomerservice.*RulesTest",
    "--reportDir", layout.buildDirectory.dir("reports/pit").get().asFile.path,
    "--sourceDirs", file("src/main/java").path
  )
}
