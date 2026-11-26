import net.minecrell.pluginyml.paper.PaperPluginDescription

plugins {
    kotlin("jvm")
    id("xyz.jpenilla.run-paper") version "2.3.1"
    id("com.gradleup.shadow") version "9.0.0-beta4"
    id("net.minecrell.plugin-yml.paper") version "0.6.0"
}

group = "dev.thebjoredcraft"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
    maven {
        name = "papermc"
        url = uri("https://repo.papermc.io/repository/maven-public/")
    }

    maven("https://repo.codemc.org/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT")
    compileOnly("dev.jorel:commandapi-bukkit-core:9.5.2")

    implementation("com.github.ben-manes.caffeine:caffeine:3.1.8")
    implementation("dev.hsbrysk:caffeine-coroutines:1.2.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")

    implementation("com.github.shynixn.mccoroutine:mccoroutine-bukkit-api:2.21.0")
    implementation("com.github.shynixn.mccoroutine:mccoroutine-bukkit-core:2.21.0")

    implementation("org.jetbrains.exposed:exposed-core:0.59.0")
    implementation("org.jetbrains.exposed:exposed-dao:0.59.0")
    implementation("org.jetbrains.exposed:exposed-jdbc:0.59.0")
    implementation ("com.sksamuel.aedile:aedile-core:2.0.3")
}

tasks.shadowJar {
    archiveFileName = "UltimateModeration-$version.jar"
}

paper {
    name = "UltimateModeration"
    main = "dev.thebjoredcraft.ultimatemoderation.UltimateModerationPaper"
    prefix = "UltimateModeration"
    author = "TheBjoRedCraft"
    website = "https://github.com/TheBjoRedCraft/UltimateModeration"
    version = "$version"
    apiVersion = "1.21.4"
    description = "A modern Minecraft moderation plugin written in Kotlin"

    serverDependencies {
        register("CommandAPI") {
            load = PaperPluginDescription.RelativeLoadOrder.BEFORE
            required = true
        }
    }
}

kotlin {
    jvmToolchain(21)
}