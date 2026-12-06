import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType
import java.util.Properties
import org.gradle.api.plugins.BasePluginExtension

/**
 * Единая настройка Android-приложения для всех проектов:
 * автоверсия, подпись, buildTypes, Compose, общий стек зависимостей.
 * Проект задаёт только namespace, applicationId и специфичные зависимости.
 */
class AndroidAppConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.application")
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

        // --- Автоверсия (как раньше, но в одном месте) ---
        val versionPropsFile = rootProject.file("version.properties")
        val versionProps = Properties().apply {
            if (versionPropsFile.exists()) versionPropsFile.inputStream().use { load(it) }
        }
        var major = (versionProps.getProperty("major") ?: "1").toInt()
        var minor = (versionProps.getProperty("minor") ?: "0").toInt()
        var patch = (versionProps.getProperty("patch") ?: "0").toInt()

        // Увеличиваем версию только при релизной сборке (APK или AAB)
        val isReleaseBuild = gradle.startParameter.taskNames.any {
            it.contains("assembleRelease") || it.contains("bundleRelease")
        }
        if (isReleaseBuild) {
            patch++
            if (patch > 9) { patch = 0; minor++ }
            if (minor > 9) { minor = 0; major++ }
            versionProps.setProperty("major", major.toString())
            versionProps.setProperty("minor", minor.toString())
            versionProps.setProperty("patch", patch.toString())
            versionProps.store(versionPropsFile.outputStream(), null)
        }
        val appVersionName = "$major.$minor.$patch"

        val libs = extensions.getByType(VersionCatalogsExtension::class.java).named("libs")
        fun lib(alias: String) = libs.findLibrary(alias).get()

        // Имя артефакта: Cycle-2.0.1 и т. п.
        extensions.configure<BasePluginExtension> {
            archivesName.set("${rootProject.name}-$appVersionName")
        }

        extensions.configure<ApplicationExtension> {
            compileSdk = 37
            compileSdkMinor = 1

            defaultConfig {
                minSdk = 29
                targetSdk = 37
                versionCode = major * 1_000_000 + minor * 1_000 + patch
                versionName = appVersionName
                testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
            }

            signingConfigs {
                create("release") {
                    // Хранилище лежит в корне проекта; пароли — в глобальном
                    // gradle.properties (C:\Users\<user>\.gradle\gradle.properties)
                    storeFile = rootProject.file("../keyApp")
                    storePassword = findProperty("KEYSTORE_PASS") as? String
                    keyAlias = findProperty("KEY_ALIAS") as? String
                    keyPassword = findProperty("KEYSTORE_PASS") as? String
                }
            }

            buildTypes {
                release {
                    isMinifyEnabled = false
                    proguardFiles(
                        getDefaultProguardFile("proguard-android-optimize.txt"),
                        "proguard-rules.pro"
                    )
                    signingConfig = signingConfigs.getByName("release")
                }
                debug {
                    signingConfig = signingConfigs.getByName("release")
                }
            }

            compileOptions {
                sourceCompatibility = JavaVersion.VERSION_17
                targetCompatibility = JavaVersion.VERSION_17
            }
            buildFeatures {
                compose = true
            }
        }

        // --- Общий стек зависимостей для всех приложений ---
        dependencies {
            add("implementation", lib("androidx-core-ktx"))
            add("implementation", lib("androidx-lifecycle-runtime-ktx"))
            add("implementation", lib("androidx-lifecycle-viewmodel-compose"))
            add("implementation", lib("androidx-activity-compose"))
            add("implementation", platform(lib("androidx-compose-bom")))
            add("implementation", lib("androidx-compose-material3"))
            add("implementation", lib("androidx-compose-ui"))
            add("implementation", lib("androidx-compose-ui-graphics"))
            add("implementation", lib("androidx-compose-ui-tooling-preview"))
            add("implementation", "androidx.compose.material:material-icons-core")

            add("testImplementation", lib("junit"))
            add("androidTestImplementation", platform(lib("androidx-compose-bom")))
            add("androidTestImplementation", lib("androidx-compose-ui-test-junit4"))
            add("androidTestImplementation", lib("androidx-espresso-core"))
            add("androidTestImplementation", lib("androidx-junit"))
            add("debugImplementation", lib("androidx-compose-ui-test-manifest"))
            add("debugImplementation", lib("androidx-compose-ui-tooling"))
        }
    }
}
