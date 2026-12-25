@file:Suppress("UnstableApiUsage")

import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
    id("kotlin-parcelize")
}

setupApp()

tasks.withType<KotlinCompile>().configureEach {
    compilerOptions {
        freeCompilerArgs.addAll(
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3ExpressiveApi",
            "-opt-in=androidx.compose.foundation.ExperimentalFoundationApi",
            "-opt-in=androidx.compose.foundation.layout.ExperimentalLayoutApi",
            "-opt-in=kotlinx.coroutines.DelicateCoroutinesApi",
            "-opt-in=kotlinx.coroutines.ObsoleteCoroutinesApi",
        )
    }
}

ksp {
    arg("room.incremental", "true")
    arg("room.schemaLocation", "$projectDir/schemas")
}

android {
    defaultConfig {
        // Amier: kunci config terkunci (cslock://), 64 hex dari -PamierLockKey (diisi CI rilis dari
        // secret keystore). Disamarkan per byte (lihat ConfigLock.maskByte) agar tidak berupa hex
        // polos di APK. Kosong bila tidak diberikan: fitur kunci nonaktif.
        val lockKeyHex = (project.findProperty("amierLockKey") as String?).orEmpty().trim()
        val maskedLockKey = if (lockKeyHex.matches(Regex("^[0-9a-fA-F]{64}$"))) {
            lockKeyHex.chunked(2).mapIndexed { i, b ->
                ((b.toInt(16) xor (0xA5 + i * 7)) and 0xff).toString(16).padStart(2, '0')
            }.joinToString("")
        } else {
            ""
        }
        buildConfigField("String", "LOCK_KEY", "\"$maskedLockKey\"")
    }
    compileOptions {
        isCoreLibraryDesugaringEnabled = true
    }
    bundle {
        language {
            enableSplit = false
        }
    }
    buildFeatures {
        buildConfig = true
        compose = true
        aidl = true
    }
    namespace = "io.nekohasekai.sagernet"
    packaging {
        jniLibs {
            useLegacyPackaging = true
        }
    }
    androidResources {
        generateLocaleConfig = true
        if (System.getenv("UKUR_LOCALE") == "1") localeFilters += listOf("en", "in")
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")

    implementation(fileTree("libs"))

    val composeBom = platform("androidx.compose:compose-bom:2026.11.01")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.material3:material3:1.6.0-alpha01")
    // Backdrop Blur (exact same miuix-blur stack as AnimeX)
    implementation("top.yukonga.miuix.kmp:miuix-shader-android:0.9.4")
    implementation("top.yukonga.miuix.kmp:miuix-blur-android:0.9.4")
    // MaterialKolor (exact same theme customization stack as AnimeX)
    implementation("com.materialkolor:material-kolor-material3:6.1.0")
    implementation("com.materialkolor:material-kolor-palette:6.1.0")
    debugImplementation("androidx.compose.ui:ui-tooling")

    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.10.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0")

    // CameraX + pure ZXing core (replaces legacy zxing-lite View library)
    val cameraXVersion = "1.7.0"
    implementation("androidx.camera:camera-core:$cameraXVersion")
    implementation("androidx.camera:camera-camera2:$cameraXVersion")
    implementation("androidx.camera:camera-lifecycle:$cameraXVersion")
    implementation("androidx.camera:camera-view:$cameraXVersion")
    implementation("com.google.zxing:core:3.5.4")

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")
    implementation("androidx.core:core-ktx:1.18.0")
    implementation("androidx.core:core-splashscreen:1.0.1")
    implementation("androidx.activity:activity-ktx:1.13.0")
    implementation("androidx.appcompat:appcompat:1.8.0")
    implementation("androidx.browser:browser:1.10.0")
    implementation("androidx.work:work-runtime-ktx:2.12.0")
    implementation("androidx.work:work-multiprocess:2.12.0")

    implementation("com.google.code.gson:gson:2.9.0")
    implementation("com.squareup.okhttp3:okhttp:5.5.1")
    implementation("org.yaml:snakeyaml:2.7")
    implementation("com.jakewharton:process-phoenix:3.0.0")
    implementation("com.esotericsoftware:kryo:5.7.1")
    implementation("com.google.guava:guava:31.0.1-android")
    implementation("org.ini4j:ini4j:0.5.4")

    val libsuVersion = "6.0.0"
    implementation("com.github.topjohnwu.libsu:core:$libsuVersion")
    implementation("com.github.topjohnwu.libsu:service:$libsuVersion")

    val roomVersion = "2.8.5"
    implementation("androidx.room:room-runtime:$roomVersion")
    ksp("androidx.room:room-compiler:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")

    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.5")
}

val buildHevTun = tasks.register("buildHevTun") {
    val hevAbis = listOf("arm64-v8a", "armeabi-v7a")
    val scriptPath = rootProject.file("buildScript/compile-hevtun.sh").absolutePath
    val workDir = rootProject.projectDir
    doLast {
        val missing = hevAbis.any { !file("src/main/jniLibs/$it/libhev-socks5-tunnel.so").exists() || !file("src/main/jniLibs/$it/libroottun.so").exists() }
        if (missing || System.getenv("FORCE_HEV") == "1") {
            val proc = ProcessBuilder("bash", scriptPath)
                .directory(workDir)
                .inheritIO()
                .start()
            val exitCode = proc.waitFor()
            if (exitCode != 0) {
                throw GradleException("compile-hevtun.sh failed with exit code $exitCode")
            }
        }
    }
}

tasks.named("preBuild") {
    dependsOn(buildHevTun)
}
