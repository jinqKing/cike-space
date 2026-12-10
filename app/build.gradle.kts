import org.gradle.api.tasks.Copy
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.compose.compiler)
}

// The local campus model is packaged only by explicit opt-in. It is intentionally
// kept out of public Git; a clone without it uses the lightweight flat-map fallback.
val bundledCampusAssets = rootProject.file("assets/bundled-private")
val hasBundledCampus = bundledCampusAssets.resolve("campus/yanyuan-v1-pico-runtime.glb").isFile
val requireBundledCampus = providers.gradleProperty("requireBundledCampusAssets").orNull?.toBoolean() == true
val includeBundledCampus = requireBundledCampus || providers.gradleProperty("includeBundledCampusAssets").orNull?.toBoolean() == true
if (includeBundledCampus) {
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
    if (includeBundledCampus) sourceSets.getByName("main").assets.srcDir(bundledCampusAssets)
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

// A tuning profile exported from the debug build can be injected into a release APK:
// ./gradlew assembleRelease -PspaceTuningFile="D:/path/to/cike-space-tuning.json"
val spaceTuningFile = providers.gradleProperty("spaceTuningFile").orNull
if (!spaceTuningFile.isNullOrBlank()) {
    val source = rootProject.file(spaceTuningFile)
    require(source.isFile) { "spaceTuningFile does not exist: ${source.path}" }
    val generatedTuningAssets = layout.buildDirectory.dir("generated/space-tuning/assets")
    val copySpaceTuning by tasks.registering(Copy::class) {
        doFirst {
            @Suppress("UNCHECKED_CAST")
            val root = groovy.json.JsonSlurper().parse(source) as? Map<String, Any?>
                ?: error("spaceTuningFile must contain a JSON object")
            require((root["schemaVersion"] as? Number)?.toInt() == 1) { "Unsupported spaceTuningFile schemaVersion" }
            require(root["app"] == "com.cike.space") { "spaceTuningFile app must be com.cike.space" }
            @Suppress("UNCHECKED_CAST")
            val settings = root["settings"] as? Map<String, Any?> ?: error("spaceTuningFile.settings is required")
            fun value(name: String, min: Double, max: Double): Double {
                val number = (settings[name] as? Number)?.toDouble() ?: error("spaceTuningFile.settings.$name must be a number")
                require(number.isFinite() && number in min..max) { "spaceTuningFile.settings.$name must be in $min..$max" }
                return number
            }
            value("modelScale", 0.65, 1.45)
            value("panelScale", 0.75, 1.35)
            value("bubbleScale", 0.65, 1.5)
        }
        from(source)
        into(generatedTuningAssets.map { it.dir("config") })
        rename { "space-tuning.json" }
    }
    android.sourceSets.getByName("main").assets.srcDir(generatedTuningAssets)
    tasks.named("preBuild").configure { dependsOn(copySpaceTuning) }
}
