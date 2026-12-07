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
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.codemc.org/repository/maven-public/")
    maven("https://jitpack.io/")
}

dependencies {
    implementation("com.github.Thebjoredcraft.kotlin-commons:kcoms-api-paper:1.1.2-SNAPSHOT")

    implementation("com.github.TheBjoRedCraft.railway:railway-config:1.1.4")
    implementation("com.github.TheBjoRedCraft.railway:railway-database:1.1.4")
}

tasks.shadowJar {
    archiveFileName = "UltimateModeration-${project.version}.jar"
}

tasks.runServer {
    minecraftVersion("26.3")
}

paper {
    name = "UltimateModeration"
    main = "dev.thebjoredcraft.ultimatemoderation.UltimateModerationPaper"
    prefix = "UltimateModeration"
    author = "TheBjoRedCraft"
    website = "https://github.com/TheBjoRedCraft/UltimateModeration"
    version = "$version"
    apiVersion = "26.3"
    description = "A modern Minecraft moderation plugin written in Kotlin"
}

kotlin {
    jvmToolchain(25)
    compilerOptions {
        freeCompilerArgs.add("-Xlambdas=class")
    }
}