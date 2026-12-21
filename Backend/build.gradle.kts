plugins {
    java
    jacoco
    id("org.springframework.boot")
    id("org.openapi.generator") version "7.28.0"
}

group = "com.managementcustomerservice"
version = "1.0.0"
val pit = configurations.create("pit")
val mapstruct = "1.6.3"

dependencies {
    implementation(platform(org.springframework.boot.gradle.plugin.SpringBootPlugin.BOM_COORDINATES))
    listOf(
        "webmvc", "security", "validation", "data-jpa", "liquibase", "mail", "security-oauth2-resource-server",
        "actuator", "opentelemetry"
    ).forEach {
        implementation("org.springframework.boot:spring-boot-starter-$it")
    }
    implementation("com.github.ben-manes.caffeine:caffeine")
    implementation("com.bucket4j:bucket4j_jdk17-core:8.23.0")
    runtimeOnly("io.micrometer:micrometer-registry-prometheus")
    runtimeOnly("org.postgresql:postgresql")
    runtimeOnly("org.webjars:swagger-ui:5.36.0")
    runtimeOnly("org.webjars:webjars-locator-lite")
    compileOnly("org.projectlombok:lombok")
    implementation("org.mapstruct:mapstruct:$mapstruct")
    annotationProcessor(platform(org.springframework.boot.gradle.plugin.SpringBootPlugin.BOM_COORDINATES))
    annotationProcessor("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok-mapstruct-binding:0.2.0")
    annotationProcessor("org.mapstruct:mapstruct-processor:$mapstruct")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("tools.jackson.dataformat:jackson-dataformat-yaml")
    testImplementation("org.springframework.boot:spring-boot-starter-security-test")
    testImplementation("com.tngtech.archunit:archunit-junit5:1.5.1")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    pit("org.pitest:pitest-command-line:1.31.1")
    pit("org.pitest:pitest-junit5-plugin:1.2.3")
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
    configOptions.set(mapOf("useSpringBoot4" to "true", "useJakartaEe" to "true",
        "interfaceOnly" to "true", "skipDefaultInterface" to "true", "useBeanValidation" to "true",
        "openApiNullable" to "false", "documentationProvider" to "none", "annotationLibrary" to "none",
        "hideGenerationTimestamp" to "true", "useTags" to "true"))
}
tasks.register<org.openapitools.generator.gradle.plugin.tasks.GenerateTask>("angularClient") {
    generatorName.set("typescript-angular")
    inputSpec.set(spec.absolutePath)
    outputDir.set(rootProject.file("Frontend/src/api").path)
    configOptions.set(mapOf("ngVersion" to "22.3.4", "providedIn" to "root"))
}
val apiSources = tasks.register<Sync>("apiSources") {
    dependsOn(tasks.openApiGenerate)
    from(layout.buildDirectory.dir("api/src/main/java"))
    into(layout.buildDirectory.dir("generated/contracts"))
    filter { it.replace("org.springframework.lang.Nullable", "org.jspecify.annotations.Nullable") }
}
sourceSets.main { java.srcDir(apiSources) }
tasks.compileJava {
    options.compilerArgs.addAll(listOf("-Xlint:-processing",
        "-Amapstruct.defaultComponentModel=spring", "-Amapstruct.unmappedTargetPolicy=ERROR"))
}
tasks.processResources { from(spec) { into("static") } }
tasks.test { useJUnitPlatform { excludeTags("postgres") } }
tasks.register<Test>("integrationTest") {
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
    args("--classPathFile", classpathFile.path, "--targetClasses", "com.managementcustomerservice.*.domain.*",
        "--excludedClasses", "*Test", "--targetTests", "com.managementcustomerservice.*RulesTest",
        "--reportDir", layout.buildDirectory.dir("reports/pit").get().asFile.path,
        "--sourceDirs", file("src/main/java").path)
}

