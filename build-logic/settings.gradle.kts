// Сборочный проект для convention-плагинов. Живёт рядом с папками проектов.
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    versionCatalogs {
        create("libs") {
            from(files("../shared/libs.versions.toml"))
        }
    }
}

rootProject.name = "build-logic"
include(":convention")
