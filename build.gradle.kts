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
    testLogging {
        // events("passed", "failed", "skipped")
        events("failed") //gdy test nie przechodzi, to loguj wszystko
        showStandardStreams = true
    }
}

