import org.openapitools.generator.gradle.plugin.tasks.GenerateTask

plugins {
    base
    id("org.openapi.generator") version "7.3.0"
}

repositories {
    mavenCentral()
}

val openApiRoot = layout.projectDirectory.dir("src/main/resources/openapi")
val sourceSpec = openApiRoot.file("openapi.yaml")
val bundledSpec = layout.buildDirectory.file("openapi/bundled/openapi.yaml")

val backendGeneratedDir = rootProject.layout.projectDirectory.dir("backend/build/generated/openapi")
val frontendGeneratedDir = rootProject.layout.projectDirectory.dir("frontend/src/api/generated")

tasks.register<Delete>("cleanOpenApiGenerated") {
    group = "openapi"
    description = "Deletes generated OpenAPI artifacts"

    delete(layout.buildDirectory.dir("openapi"))
    delete(backendGeneratedDir)
    delete(frontendGeneratedDir)
}

tasks.register<Exec>("lintOpenApi") {
    group = "openapi"
    description = "Lints the OpenAPI specification with Redocly"

    workingDir(projectDir)
    commandLine(
        "npx",
        "@redocly/cli@latest",
        "lint",
        sourceSpec.asFile.absolutePath
    )
}

tasks.register<Exec>("bundleOpenApi") {
    group = "openapi"
    description = "Bundles and dereferences the OpenAPI specification"

    dependsOn("lintOpenApi")

    doFirst {
        bundledSpec.get().asFile.parentFile.mkdirs()
    }

    workingDir(projectDir)
    commandLine(
        "npx",
        "@redocly/cli@latest",
        "bundle",
        sourceSpec.asFile.absolutePath,
        "--dereferenced",
        "--output",
        bundledSpec.get().asFile.absolutePath
    )
}

tasks.register<GenerateTask>("generateBackendApi") {
    group = "openapi"
    description = "Generates Spring interfaces and DTOs for the backend"

    dependsOn("bundleOpenApi")

    generatorName.set("spring")
    inputSpec.set(bundledSpec.get().asFile.absolutePath)
    outputDir.set(backendGeneratedDir.asFile.absolutePath)

    apiPackage.set("com.weconnect.openapi.api")
    modelPackage.set("com.weconnect.openapi.model")
    invokerPackage.set("com.weconnect.openapi.invoker")

    configOptions.set(
        mapOf(
            "interfaceOnly" to "true",
            "useSpringBoot3" to "true",
            "dateLibrary" to "java8",
            "useBeanValidation" to "true",
            "openApiNullable" to "false",
            "skipDefaultInterface" to "false",
            "useTags" to "true"
        )
    )

    globalProperties.set(
        mapOf(
            "apis" to "",
            "models" to "",
            "supportingFiles" to "ApiUtil.java"
        )
    )
}

tasks.register<GenerateTask>("generateFrontendSdk") {
    group = "openapi"
    description = "Generates TypeScript SDK for the frontend"

    dependsOn("bundleOpenApi")

    generatorName.set("typescript-fetch")
    inputSpec.set(bundledSpec.get().asFile.absolutePath)
    outputDir.set(frontendGeneratedDir.asFile.absolutePath)

    configOptions.set(
        mapOf(
            "supportsES6" to "true",
            "typescriptThreePlus" to "true",
            "useSingleRequestParameter" to "true",
            "modelPropertyNaming" to "original",
            "enumPropertyNaming" to "original"
        )
    )

    globalProperties.set(
        mapOf(
            "apis" to "",
            "models" to "",
            "supportingFiles" to ""
        )
    )
}

tasks.register("generateOpenApiArtifacts") {
    group = "openapi"
    description = "Runs the full OpenAPI pipeline: lint, bundle, backend generation, frontend generation"

    dependsOn(
        "cleanOpenApiGenerated",
        "generateBackendApi",
        "generateFrontendSdk"
    )
}

tasks.register("prepareKotlinBuildScriptModel")