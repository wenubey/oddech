plugins {
    alias(libs.plugins.oddech.kmp.feature)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:location"))
        }
    }
}
