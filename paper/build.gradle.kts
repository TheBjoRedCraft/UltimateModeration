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
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")

    implementation("com.github.ben-manes.caffeine:caffeine:3.1.8")
    implementation("com.sksamuel.aedile:aedile-core:2.0.3")

    implementation("org.incendo:cloud-paper:2.0.2-SNAPSHOT")
    implementation("org.incendo:cloud-kotlin-coroutines:2.0.0")
    implementation("org.incendo:cloud-kotlin-extensions:2.0.0")

    implementation("com.github.shynixn.mccoroutine:mccoroutine-folia-api:2.23.0")
    implementation("com.github.shynixn.mccoroutine:mccoroutine-folia-core:2.23.0")

    implementation("com.github.TheBjoRedCraft.railway:railway-config:1.1.1")
    implementation("com.github.TheBjoRedCraft.railway:railway-database:1.1.0")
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