// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    id("com.android.application") version "8.7.2" apply false
    id("org.jetbrains.kotlin.android") version "2.1.10" apply false
    // Этот плагин обязателен для Kotlin 2.0+ с Compose
    id("org.jetbrains.kotlin.plugin.compose") version "2.1.10" apply false
    id("com.google.devtools.ksp") version "2.1.10-1.0.29" apply false
}

tasks.register("clean", Delete::class) {
    delete(layout.buildDirectory.asFile)
}