plugins {
    alias(libs.plugins.oddech.kmp.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":core:model"))
            implementation(libs.koin.core)
        }
    }
}
