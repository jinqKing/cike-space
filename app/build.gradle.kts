plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.compose.compiler)
}

// Large campus models are local-only and opt-in. The default clone/build uses the lightweight flat map.
val includeCampus3d = providers.gradleProperty("includeCampus3d").orNull?.toBoolean() == true
val wristTimelineLab = providers.gradleProperty("wristTimelineLab").orNull?.toBoolean() == true

android {
    namespace = "com.cike.space"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.cike.space"
        minSdk = 35
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        buildConfigField("boolean", "WRIST_TIMELINE_LAB", "false")

        testInstrumentationRunner = "com.cike.space.memory.PhotoTestRunner"
        ndk { abiFilters.add("arm64-v8a") }
    }

    buildTypes {
        debug {
            buildConfigField("boolean", "WRIST_TIMELINE_LAB", wristTimelineLab.toString())
        }
        release {
            buildConfigField("boolean", "WRIST_TIMELINE_LAB", "false")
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
    androidResources { noCompress += "glb" }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    providers.gradleProperty("photoSamplesDir").orNull?.let { sampleDirectory ->
        val samples = rootProject.file(sampleDirectory)
        require(samples.isDirectory) {
            "Photo QA sample directory does not exist: ${samples.path}. See qa-photo/README.md."
        }
        sourceSets.getByName("androidTest").assets.srcDir(samples)
    }
    if (includeCampus3d) {
        val optionalCampusAssets = rootProject.file("assets/debug")
        val previewModel = optionalCampusAssets.resolve("campus/yanyuan-v1-pico-preview.glb")
        require(previewModel.isFile) {
            "Optional PICO campus preview is missing: ${previewModel.path}. See assets/debug/campus/README.md."
        }
        sourceSets.getByName("debug").assets.srcDir(optionalCampusAssets)
        sourceSets.getByName("debug").assets.exclude("**/README.md")
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(platform(libs.spatial.bom))
    implementation(libs.spatial.core)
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
