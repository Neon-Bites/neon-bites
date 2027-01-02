plugins { id("com.android.application"); kotlin("android") }
val keyPass = rootProject.file("../neon-bites-android/key.properties").let { if (it.exists()) it.readText().substringAfter("password=").trim() else "" }          // kept out of the repository, like the key itself
val build = rootProject.file("version.txt").readText().trim().toInt()
android {
    namespace = "com.neonbites.app"; compileSdk = 36
    defaultConfig { applicationId = "com.neonbites.app"; minSdk = 24; targetSdk = 36; versionCode = build; versionName = rootProject.file("../version-name.txt").readText().trim() }
    sourceSets["main"].assets.srcDir(rootProject.file("assets"))
    androidResources { noCompress += listOf("ogg", "wav", "webp") }
    signingConfigs { create("own") { storeFile = rootProject.file("../neon-bites-android/neonbites.keystore"); storePassword = keyPass; keyAlias = "neonbites"; keyPassword = keyPass } }
    buildTypes {
        release { isMinifyEnabled = true; isShrinkResources = true; proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "rules.pro"); signingConfig = signingConfigs["own"] }
        debug { signingConfig = signingConfigs["own"] }
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    testOptions { unitTests.isIncludeAndroidResources = true; unitTests.all { it.maxHeapSize = "3g"; it.systemProperty("robolectric.graphicsMode", "NATIVE"); it.systemProperty("robolectric.offline", "true"); it.systemProperty("robolectric.dependency.dir", "/home/user/.robo"); it.systemProperty("shots", rootProject.file("tests/shots").path); System.getenv("ONLY")?.let { o -> it.systemProperty("only", o) }; it.testLogging.showStandardStreams = true; it.outputs.upToDateWhen { false } } }
    lint { checkReleaseBuilds = false }
}
kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
dependencies { implementation(project(":shared")); implementation("androidx.profileinstaller:profileinstaller:1.4.1")          // lets Android optimise the game early
    testImplementation("org.robolectric:robolectric:4.14.1"); testImplementation("junit:junit:4.13.2") }
