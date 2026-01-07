plugins {
    kotlin("jvm") version "2.2.0"
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

group = "me.jonghyeon"
version = providers.gradleProperty("version").orElse("1.0-SNAPSHOT").get()

base {
    archivesName.set("fftj_kt")
}

tasks.jar {
    archiveClassifier.set("thin")
}

tasks.shadowJar {
    archiveClassifier.set("")
    dependencies {
        exclude(dependency("net.imagej:ij:.*"))
        exclude(dependency("org.jetbrains.kotlin:kotlin-reflect:.*"))
        exclude(dependency("org.jetbrains.kotlin:kotlin-test:.*"))
        exclude(dependency("org.jetbrains.kotlin:kotlin-test-junit5:.*"))
        exclude(dependency("org.junit.jupiter:junit-jupiter:.*"))
    }
}

tasks.assemble {
    dependsOn(tasks.shadowJar)
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("net.imagej:ij:1.54k")
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}
kotlin {
    jvmToolchain(8)
}