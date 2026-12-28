import java.net.URL

plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "com.gitpush.app"
    compileSdk = 34
    defaultConfig { applicationId = "com.jikocuek.push"; minSdk = 26; targetSdk = 34; versionCode = (project.findProperty("verCode") as String?)?.toIntOrNull() ?: 31; versionName = "10.2"; resourceConfigurations += listOf("en", "id")
        // diisi otomatis oleh GitHub Actions (pemilik/nama-repo); kosong bila build lokal
        buildConfigField("String", "UPDATE_REPO", "\"${System.getenv("GITHUB_REPOSITORY") ?: ""}\"") }
    buildFeatures { compose = true; buildConfig = true }
    lint { checkReleaseBuilds = false }
    composeOptions { kotlinCompilerExtensionVersion = "1.5.14" }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions {
        jvmTarget = "17"
    }
    signingConfigs {
        create("tetap") {
            storeFile = file("gitpush.keystore"); storeType = "pkcs12"
            // Utamakan GitHub Secret KS_PASS (env) atau -PksPass=...; bila kosong, pakai password lama supaya build tetap jalan.
            // Untuk keamanan penuh: isi secret KS_PASS lalu hapus nilai cadangan di baris bawah ini.
            val ksPass = System.getenv("KS_PASS")?.takeIf { it.isNotBlank() }
                ?: (project.findProperty("ksPass") as String?)?.takeIf { it.isNotBlank() }
                ?: "9a8da063cff690b8d326177a"
            storePassword = ksPass; keyAlias = "gitpush"; keyPassword = ksPass
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = true    // R8 aktif supaya aplikasi lebih ringan dan mulus
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("tetap")   // kunci tetap: APK baru bisa menimpa yang lama
        }
    }
    packaging { resources { excludes += listOf("/META-INF/{AL2.0,LGPL2.1}", "/META-INF/*.version", "DebugProbesKt.bin", "kotlin-tooling-metadata.json") } }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.09.00"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.work:work-runtime-ktx:2.9.1")
    implementation("androidx.documentfile:documentfile:1.0.1")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("io.coil-kt:coil-compose:2.7.0")   // gambar README
    implementation("io.coil-kt:coil-gif:2.7.0")       // GIF / WebP animasi
    implementation("io.coil-kt:coil-svg:2.7.0")       // badge SVG
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
}

// Plus Jakarta Sans (variable) — diunduh otomatis saat build bila belum ada
val fontFile = file("src/main/res/font/plus_jakarta_sans.ttf")
val downloadFont = tasks.register("downloadFont") {
    outputs.file(fontFile)
    onlyIf { !fontFile.exists() }
    doLast {
        fontFile.parentFile.mkdirs()
        val urls = listOf(
            "https://github.com/google/fonts/raw/main/ofl/plusjakartasans/PlusJakartaSans%5Bwght%5D.ttf",
            "https://cdn.jsdelivr.net/gh/google/fonts@main/ofl/plusjakartasans/PlusJakartaSans%5Bwght%5D.ttf"
        )
        var ok = false
        for (u in urls) {
            try {
                val bytes = URL(u).openStream().use { it.readBytes() }
                if (bytes.size > 50_000 && bytes[0].toInt() == 0 && bytes[1].toInt() == 1) { fontFile.writeBytes(bytes); ok = true; break }
            } catch (e: Exception) { println("Font download gagal dari $u: ${e.message}") }
        }
        if (!ok) throw GradleException("Tidak bisa mengunduh Plus Jakarta Sans. Taruh file TTF-nya manual di app/src/main/res/font/plus_jakarta_sans.ttf")
    }
}
tasks.named("preBuild") { dependsOn(downloadFont) }

// Peringatan (bukan kegagalan) bila masih memakai password cadangan
tasks.matching { it.name == "validateSigningRelease" }.configureEach {
    doFirst {
        if (System.getenv("KS_PASS").isNullOrBlank() && (project.findProperty("ksPass") as String?).isNullOrBlank())
            logger.warn("PERINGATAN: KS_PASS belum diset, memakai password cadangan. Isi secret KS_PASS lalu hapus cadangan di app/build.gradle.kts.")
    }
}
