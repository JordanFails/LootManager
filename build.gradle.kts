plugins {
    kotlin("jvm") version "2.4.0-Beta1"
    id("com.gradleup.shadow") version "9.4.1"
    id("xyz.jpenilla.run-paper") version "3.0.2"
}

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
    // Spigot 1.8.8
    compileOnly("org.spigotmc:spigot:1.8.8-R0.1-SNAPSHOT")

    compileOnly("com.github.PlaceholderAPI:PlaceholderAPI:2.11.6")
    compileOnly("com.github.milkbowl:vault:1.7.3")
//    compileOnly("com.github.dmulloy2:protocollib:5.3.0")
//    compileOnly("de.tr7zw:item-nbt-api-plugin:2.15.0")
//    compileOnly(files("libs/worldguard.jar"))
//    compileOnly("com.sk89q.worldedit:worldedit-bukkit:6.1.1-SNAPSHOT")
//    compileOnly("com.github.decentsoftware-eu:decentholograms:2.8.6")
    compileOnly("me.jordanfails:unify-legacy:1.0-SNAPSHOT")
//    compileOnly(files("libs/swoftyworldmanager-api-4.0.1.jar"))
    implementation("com.fasterxml.jackson.core:jackson-annotations:2.21")
    implementation("com.fasterxml.jackson.core:jackson-databind:2.21.2")
}
val targetJavaVersion = 8
kotlin {
    jvmToolchain(targetJavaVersion)
}

tasks.build {
    dependsOn(tasks.shadowJar)
}

tasks.jar {
    enabled = false
}
