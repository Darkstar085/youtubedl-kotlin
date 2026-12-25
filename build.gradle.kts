plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

allprojects {
    group = "io.github.darkstar085.youtubedl-kotlin"
    version = "1.0.3"
}

tasks.register<Delete>("clean") {
    delete(rootProject.layout.buildDirectory)
}
