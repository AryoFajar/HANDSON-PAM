import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    kotlin("jvm") version "2.4.20" apply false
}

// Output build ditaruh di luar OneDrive, karena OneDrive mengunci folder build
// sehingga Gradle gagal menghapusnya ("Could not delete ... META-INF").
allprojects {
    layout.buildDirectory.set(
        File(System.getProperty("user.home"), "gradle-build/${rootProject.name}/${project.name}")
    )
}

subprojects {
    apply(plugin = "org.jetbrains.kotlin.jvm")
    apply(plugin = "application")

    repositories {
        mavenCentral()
    }

    extensions.configure<JavaPluginExtension> {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    tasks.withType<KotlinCompile>().configureEach {
        compilerOptions.jvmTarget.set(JvmTarget.JVM_17)
    }

    extensions.configure<JavaApplication> {
        mainClass.set(if (project.name.endsWith("-solusi")) "SolusiKt" else "LatihanKt")
    }

    if (file("src/main/kotlin/Solusi.kt").exists() && project.name.endsWith("-latihan")) {
        tasks.register<JavaExec>("runSolusi") {
            group = "application"
            description = "Menjalankan Solusi.kt di modul latihan"
            classpath = project.extensions.getByType<SourceSetContainer>()["main"].runtimeClasspath
            mainClass.set("solusi.SolusiKt")
        }
    }
}
