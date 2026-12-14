plugins {
    kotlin("jvm") version "2.5.0"
    application
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(25)
}

application {
    mainClass = "MainKt"
}

tasks.test {
    useJUnitPlatform()
}

