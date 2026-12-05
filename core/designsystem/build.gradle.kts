plugins {
    alias(libs.plugins.oddech.kmp.compose)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":core:model"))
        }
    }
}
