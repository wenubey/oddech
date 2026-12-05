import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

dependencies {
    implementation(project(":shared"))

    implementation(libs.compose.ui)
    implementation(libs.kotlinx.coroutines.swing)

    implementation(libs.compose.uiToolingPreview)
}

compose.desktop {
    application {
        mainClass = "com.wenubey.oddech.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "Oddech"
            // Same -PversionName as the Android build; DMG needs MAJOR > 0.
            packageVersion = providers.gradleProperty("versionName").orNull ?: "1.0.0"
            description = "Air quality in Poland, from GIOŚ stations"
            vendor = "wenubey"
            // jpackage bundles a trimmed runtime. java.sql is for the SQLite JDBC driver, which jdeps
            // does not detect; the other two are what suggestRuntimeModules reports.
            modules("java.instrument", "java.sql", "jdk.unsupported")

            macOS {
                bundleID = "com.wenubey.oddech"
                iconFile.set(project.file("icons/oddech.icns"))
            }
            windows {
                iconFile.set(project.file("icons/oddech.ico"))
                menuGroup = "Oddech"
                shortcut = true
                // Fixed forever: Windows uses it to upgrade an installed version in place.
                upgradeUuid = "B805B9B6-4D3F-42B4-9B7C-D509D074FFC7"
            }
            linux {
                iconFile.set(project.file("src/main/resources/oddech.png"))
            }
        }
    }
}
