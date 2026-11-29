import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.sqldelight)
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
            // SQLDelight's native driver calls the system SQLite library but does not link it for us.
            // Without this the Xcode link step fails with "_sqlite3_* symbols not found".
            linkerOpts.add("-lsqlite3")
        }
    }
    
    jvm()
    
    android {
       namespace = "com.mehmtcan.brainscroll.shared"
       compileSdk = libs.versions.android.compileSdk.get().toInt()
       minSdk = libs.versions.android.minSdk.get().toInt()
    
       compilerOptions {
           jvmTarget = JvmTarget.JVM_11
       }
       androidResources {
           enable = true
       }
       withHostTest {
           isIncludeAndroidResources = true
       }
       withDeviceTestBuilder {
           sourceSetTreeName = "test"
       }.configure {
           instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
       }
    }
    
    sourceSets {
        iosMain.dependencies {
            implementation(libs.sqldelight.nativeDriver)
            implementation(libs.ktor.client.darwin)
            // In-app purchases. Android and iOS only: the desktop build has no store (see ui/pro/StoreBilling.kt).
            implementation(libs.purchases.kmp.core)
        }
        jvmMain.dependencies {
            implementation(libs.sqldelight.sqliteDriver)
            implementation(libs.ktor.client.okhttp)
        }
        androidMain.dependencies {
            implementation(libs.sqldelight.androidDriver)
            implementation(libs.purchases.kmp.core)
            // The phone's own Google account chooser (Credential Manager), used once GOOGLE_WEB_CLIENT_ID is set.
            implementation(libs.androidx.credentials)
            // The background job that keeps the app icon right when the app is closed (AppIconWork.android.kt).
            implementation(libs.androidx.work.runtime)
            implementation(libs.androidx.credentials.playServices)
            implementation(libs.google.googleid)
            implementation(libs.ktor.client.okhttp)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.compose.uiTooling)
        }
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.ui)
            implementation(libs.compose.ui.backhandler)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.kotlinx.coroutinesCore)
            implementation(libs.sqldelight.runtime)
            implementation(libs.sqldelight.coroutines)
            implementation(libs.supabase.auth)
            implementation(libs.supabase.postgrest)
            implementation(libs.supabase.functions)
            implementation(libs.kotlinx.serialization.json)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutinesTest)
        }
        jvmTest.dependencies {
            // Headless Compose UI tests (render the real screens on the JVM and take screenshots).
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutinesSwing) // provides Dispatchers.Main for viewModelScope
            @OptIn(org.jetbrains.compose.ExperimentalComposeLibrary::class)
            implementation(compose.uiTest)
        }
    }
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)
}

sqldelight {
    databases {
        create("BrainScrollDatabase") {
            packageName.set("com.mehmtcan.brainscroll.db")
        }
    }
}

// Tests must never touch the real database in the home folder.
tasks.withType<Test>().configureEach {
    systemProperty("brainscroll.database", ":memory:")
}
