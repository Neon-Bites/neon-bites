plugins { kotlin("multiplatform"); id("com.android.library") }
kotlin {
    jvmToolchain(21)
    androidTarget { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
    if (project.hasProperty("apple")) { jvm { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }; iosArm64(); iosSimulatorArm64() }          // iPhone, and a normal computer for its tests
    if (project.hasProperty("check")) js { nodejs() }          // gradle -Pcheck :shared:compileKotlinJs proves that nothing here needs Android or Java
}
android { namespace = "com.neonbites.shared"; compileSdk = 36; defaultConfig { minSdk = 24 }; compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 } }
