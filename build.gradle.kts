fun property(name: String) = project.property(name).toString()

plugins {
    id("java")
    id("com.gradleup.shadow") version "9.4.3"
}

group = "me.buggyal"
version = property("pluginVersion")

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(property("javaVersion")))
    }
}

repositories {
    mavenCentral()
    maven {
        name = "hytale-release"
        url = uri("https://maven.hytale.com/release")
    }
    maven { url = uri("https://jitpack.io") }
}

dependencies {
    compileOnly("com.hypixel.hytale:Server:${property("hytaleVersion")}")
    implementation("com.github.Zoltus:TinyMessage:${property("tinyMessageVersion")}")
}

tasks.shadowJar {
    archiveBaseName.set("hytools")
    archiveVersion.set(property("pluginVersion") as String)
    archiveClassifier.set("")
    mergeServiceFiles()
}

tasks.build {
    dependsOn(tasks.shadowJar)
}

tasks.processResources {
    val stringProps = project.properties
        .filterValues { it is String }
        .mapValues { it.value.toString() }
    inputs.properties(stringProps)
    filesMatching("manifest.json") {
        expand(stringProps)
    }
}