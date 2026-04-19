plugins {
    kotlin("jvm") version "2.4.0-Beta1"
    id("com.gradleup.shadow") version "9.4.1"
    id("xyz.jpenilla.run-paper") version "3.0.2"
}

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
//    compileOnly("com.github.milkbowl:vault:1.7.3")
//    compileOnly("com.github.dmulloy2:protocollib:5.3.0")
//    compileOnly("de.tr7zw:item-nbt-api-plugin:2.15.0")
//    compileOnly(files("libs/worldguard.jar"))
//    compileOnly("com.sk89q.worldedit:worldedit-bukkit:6.1.1-SNAPSHOT")
//    compileOnly("com.github.decentsoftware-eu:decentholograms:2.8.6")
    compileOnly("me.jordanfails:unify-legacy:1.0-SNAPSHOT")
//    compileOnly(files("libs/swoftyworldmanager-api-4.0.1.jar"))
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
    archiveClassifier.set("plain")
}

tasks.shadowJar {
    archiveClassifier.set("")
    relocate("com.fasterxml.jackson", "me.jordanfails.lootmanager.libs.jackson")

    dependencies {
        exclude(dependency("org.jetbrains:annotations"))
    }
}
