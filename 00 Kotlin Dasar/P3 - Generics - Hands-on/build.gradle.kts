plugins {
    kotlin("jvm") version "2.4.20" apply false
}

// Keep generated files outside OneDrive, which can mark output directories read-only.
val oneDriveRoots = listOfNotNull(
    System.getenv("OneDrive"),
    System.getenv("OneDriveConsumer"),
    System.getenv("OneDriveCommercial")
).map { file(it).toPath().toAbsolutePath().normalize() }

if (oneDriveRoots.any { rootDir.toPath().toAbsolutePath().normalize().startsWith(it) }) {
    val projectKey = "${rootProject.name}-${Integer.toHexString(rootDir.absolutePath.hashCode())}"
    val localBuildRoot = gradle.gradleUserHomeDir.resolve("local-builds/$projectKey")
    allprojects {
        layout.buildDirectory.set(localBuildRoot.resolve(if (path == ":") "root" else path.drop(1).replace(':', '/')))
    }
}

subprojects {
    apply(plugin = "org.jetbrains.kotlin.jvm")

    repositories {
        mavenCentral()
    }

    // Samakan JVM target Java & Kotlin agar build konsisten di JDK berapa pun.
    extensions.configure<JavaPluginExtension> {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
        compilerOptions.jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }

    // Latihan.kt dan Solusi.kt ada di folder yang sama, tapi di-compile terpisah:
    // Latihan yang belum selesai (belum bisa di-compile) tidak menghalangi Solusi.
    val javaSourceSets = extensions.getByType<SourceSetContainer>()
    val solusiSourceSet = javaSourceSets.create("solusi")
    extensions.configure<org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension> {
        sourceSets.named("main") { kotlin.exclude("Solusi.kt") }
        sourceSets.named("solusi") {
            kotlin.srcDir("src/main/kotlin")
            kotlin.include("Solusi.kt")
        }
    }

    // ./gradlew :handsonN-latihan:runLatihan
    tasks.register<JavaExec>("runLatihan") {
        group = "application"
        description = "Menjalankan Latihan.kt"
        classpath = javaSourceSets.getByName("main").runtimeClasspath
        mainClass.set("LatihanKt")
        jvmArgs("-Xms16m", "-Xmx64m", "-XX:+UseSerialGC")
    }

    // ./gradlew :handsonN-latihan:runSolusi
    tasks.register<JavaExec>("runSolusi") {
        group = "application"
        description = "Menjalankan Solusi.kt"
        classpath = solusiSourceSet.runtimeClasspath
        mainClass.set("solusi.SolusiKt")
        jvmArgs("-Xms16m", "-Xmx64m", "-XX:+UseSerialGC")
    }
}
