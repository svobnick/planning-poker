import org.jetbrains.kotlin.gradle.dsl.JvmTarget

description = "backend"

val jvmTargetVersion = providers.gradleProperty("jvmTargetVersion").get()

plugins {
    kotlin("jvm")
    kotlin("plugin.spring")
    id("org.springframework.boot")
    id("io.spring.dependency-management")
}

java {
    sourceCompatibility = JavaVersion.toVersion(jvmTargetVersion)
    targetCompatibility = JavaVersion.toVersion(jvmTargetVersion)
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xjsr305=strict")
        jvmTarget.set(JvmTarget.fromTarget(jvmTargetVersion))
    }
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-websocket")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("tools.jackson.module:jackson-module-kotlin")

    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.mockito.kotlin:mockito-kotlin:6.4.0")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// The jar serves the frontend from classpath:/static (see SpaConfig).
// -PskipFrontendBuild takes an already built frontend/dist as is (used by the Dockerfile).
tasks.bootJar {
    archiveFileName.set("planning-poker.jar")
    if (!providers.gradleProperty("skipFrontendBuild").isPresent) {
        dependsOn(":frontend:npmBuild")
    }
    from(rootProject.layout.projectDirectory.dir("frontend/dist")) {
        into("BOOT-INF/classes/static")
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
    }
}
