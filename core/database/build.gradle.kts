plugins {
    alias(libs.plugins.oddech.kmp.library)
    alias(libs.plugins.sqldelight)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.sqldelight.runtime)
            implementation(libs.sqldelight.coroutines)
        }
        androidMain.dependencies { implementation(libs.sqldelight.androidDriver) }
        iosMain.dependencies { implementation(libs.sqldelight.nativeDriver) }
        jvmMain.dependencies { implementation(libs.sqldelight.sqliteDriver) }
        jvmTest.dependencies { implementation(libs.sqldelight.sqliteDriver) }
    }
}

sqldelight {
    databases {
        create("OddechDatabase") {
            packageName.set("com.wenubey.oddech.core.database")
        }
    }
}
