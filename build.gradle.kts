plugins {
    kotlin("jvm") version "2.3.0-Beta2"
    id("com.gradleup.shadow") version "8.3.0"
    id("xyz.jpenilla.run-paper") version "2.3.1"
    id("maven-publish")
}

group = "me.jordanfails"
version = "1.0-SNAPSHOT"

val jacksonAnnotationsVersion = "2.21"
val jacksonVersion = "2.21.2"

repositories {
    mavenCentral()
    mavenLocal()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.aikar.co/content/groups/aikar/")
    maven("https://jitpack.io")
    maven("https://repo.codemc.io/repository/maven-public")
    maven("https://maven.enginehub.org/repo/")
    maven("https://repo.glaremasters.me/repository/concuncan/")
}

dependencies {
    implementation(kotlin("stdlib"))

    // Spigot 1.8.8
    compileOnly("org.spigotmc:spigot:1.8.8-R0.1-SNAPSHOT")

    compileOnly("com.github.PlaceholderAPI:PlaceholderAPI:2.11.6")
    compileOnly("me.jordanfails:unify-legacy:1.0-SNAPSHOT")
    implementation("com.fasterxml.jackson.core:jackson-annotations:$jacksonAnnotationsVersion")
    implementation("com.fasterxml.jackson.core:jackson-core:$jacksonVersion")
    implementation("com.fasterxml.jackson.core:jackson-databind:$jacksonVersion")
}
val targetJavaVersion = 8

kotlin {
    jvmToolchain(targetJavaVersion)
}

tasks.build {
    dependsOn("shadowJar")
}

tasks.processResources {
    val props = mapOf("version" to version.toString())
    inputs.properties(props)

    filesMatching("plugin.yml") {
        expand(props)
    }
}

tasks.jar {
    archiveBaseName.set("LootManager-18")
    archiveVersion.set(version.toString())
    archiveClassifier.set("") // ← produces finallycustom-1.0-SNAPSHOT.jar
}

tasks.shadowJar {
    archiveClassifier.set("")
    relocate("com.fasterxml.jackson", "me.jordanfails.lootmanager.libs.jackson")

    dependencies {
        exclude(dependency("org.jetbrains:annotations"))
    }
}

tasks.processResources {
    val props = mapOf("version" to version)
    inputs.properties(props)
    filteringCharset = "UTF-8"
    filesMatching("plugin.yml") {
        expand(props)
    }
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            groupId = group.toString()
            artifactId = "lootmanager"
            version = version.toString()

            // Publish ONLY the shadow jar
            artifact(tasks.shadowJar.get().archiveFile)

            pom {
                name.set("LootManager")
                description.set("Loot Manager Plugin")
            }
        }
    }
    repositories {
        mavenLocal()
    }
}
