plugins {
    alias(libs.plugins.oddech.kmp.compose)
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    listOf(iosArm64(), iosSimulatorArm64()).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
            binaryOption("bundleId", "com.wenubey.oddech.shared")
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":core:model"))
            implementation(project(":core:data"))
            implementation(project(":core:database"))
            implementation(project(":core:location"))
            implementation(project(":core:designsystem"))
            implementation(project(":feature:stations"))
            implementation(project(":feature:station"))
            implementation(project(":feature:map"))
            implementation(project(":feature:settings"))
            implementation(libs.compose.materialIconsCore)
            api(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.androidx.navigation.compose)
        }
    }
}
