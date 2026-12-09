plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.compose.compiler)
}

// The approved local campus model is packaged into the APK when present. It is
// intentionally kept out of public Git; a clone without it uses the neutral fallback.
val bundledCampusAssets = rootProject.file("assets/bundled-private")
val hasBundledCampus = bundledCampusAssets.resolve("campus/yanyuan-v1-pico-runtime.glb").isFile
if (providers.gradleProperty("requireBundledCampusAssets").orNull?.toBoolean() == true) {
    require(hasBundledCampus) {
        "The local Yanyuan PICO model is required. Restore assets/bundled-private/campus; see its README."
    }
}

android {
    namespace = "com.cike.space"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.cike.space"
        minSdk = 35
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "com.cike.space.memory.PhotoTestRunner"
        ndk { abiFilters.addAll(listOf("arm64-v8a", "x86_64")) }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    androidResources { noCompress += listOf("glb", "tflite") }
    buildFeatures {
        compose = true
    }
    providers.gradleProperty("photoSamplesDir").orNull?.let { sampleDirectory ->
        val samples = rootProject.file(sampleDirectory)
        require(samples.isDirectory) {
            "Photo QA sample directory does not exist: ${samples.path}. See qa-photo/README.md."
        }
        sourceSets.getByName("androidTest").assets.srcDir(samples)
    }
    val localDemoPhotos = rootProject.file("assets/local-memory")
    if (localDemoPhotos.resolve("demo-memory").isDirectory) {
        sourceSets.getByName("debug").assets.srcDir(localDemoPhotos)
    }
    if (hasBundledCampus) sourceSets.getByName("main").assets.srcDir(bundledCampusAssets)
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(platform(libs.spatial.bom))
    implementation(libs.spatial.core)
    implementation(libs.spatial.ml.securemr)
    implementation(libs.spatial.ml.readback)
    implementation(libs.spatial.ui.platform)
    implementation(libs.spatial.ui.foundation)
    implementation(libs.spatial.ui.design)
    implementation(libs.spatial.ui.sense)
    implementation(libs.spatial.ui.tracking)
    implementation(libs.androidx.ui.tooling)
    implementation(libs.androidx.annotation)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.exifinterface)
    implementation(libs.androidx.activity.compose)
    implementation(libs.litert)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    debugImplementation(libs.androidx.ui.tooling.preview)
}

configurations.all {
    resolutionStrategy {
        exclude("androidx.compose.ui", "ui")
        exclude("androidx.compose.ui", "ui-graphics")
        exclude("androidx.compose.ui", "ui-text")
        exclude("androidx.compose.foundation", "foundation")
    }
}
