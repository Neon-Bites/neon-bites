/* The iPhone and iPad part. Only built with -Papple (see settings.gradle.kts), so the Android build stays as it is.
commonMain: drawing and pictures with Skia. It also runs on a normal computer, where jvmTest checks it.
iosMain: the window, touch, sound and the save file. */
plugins { kotlin("multiplatform") }

kotlin {
    jvm { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
    listOf(iosArm64(), iosSimulatorArm64()).forEach {
        it.binaries.framework {
            baseName = "NeonBitesKit"
            isStatic = true
            binaryOption("bundleId", "com.neonbites.kit")
        }
        it.binaries.test(
            "full",
            listOf(org.jetbrains.kotlin.gradle.plugin.mpp.NativeBuildType.RELEASE),
        )
    }
    sourceSets {
        commonMain.dependencies {
            implementation(project(":shared"))
            implementation("org.jetbrains.skiko:skiko:0.9.37.3")
        }
        iosTest.dependencies { implementation(kotlin("test")) }
        jvmTest.dependencies {
            implementation("junit:junit:4.13.2")
            implementation("org.jetbrains.skiko:skiko-awt-runtime-linux-x64:0.9.37.3")
        }
    }
}

tasks.withType<Test> {
    maxHeapSize = "3g"
    systemProperty("assets", rootProject.file("assets").path)
    systemProperty("shots", rootProject.file("tests/apple-shots").path)
    testLogging.showStandardStreams = true
    outputs.upToDateWhen { false }
}
