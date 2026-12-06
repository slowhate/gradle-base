plugins {
    `kotlin-dsl`
}

repositories {
    google()
    mavenCentral()
}

dependencies {
    // Плагины нужны во время исполнения, поэтому implementation (не compileOnly)
    implementation(libs.android.gradle.plugin)
    implementation(libs.kotlin.compose.gradle.plugin)
}

gradlePlugin {
    plugins {
        register("androidApp") {
            id = "myapps.android.application"
            implementationClass = "AndroidAppConventionPlugin"
        }
    }
}
