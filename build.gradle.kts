plugins {
    application
}

group = "aoc"
version = "1.0-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(26)
    }
}

repositories {
    mavenCentral()
}

application {
    mainClass = "aoc.Main"
}

tasks.named<JavaExec>("run") {
    workingDir = rootDir // resolves "inputs/" from the project root
    standardInput = System.`in`
}
