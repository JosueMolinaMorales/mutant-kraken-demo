plugins {
    kotlin("jvm") version "2.0.21"
}

group = "com.example"
version = "0.1.0"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}

// Targets Java 17 bytecode with any JDK 17 or newer. A strict jvmToolchain(17)
// would need a JDK 17 installed (or a toolchain download plugin) on every machine.
kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}
