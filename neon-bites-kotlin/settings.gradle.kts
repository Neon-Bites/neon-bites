pluginManagement { repositories { google(); maven("https://maven-central.storage-download.googleapis.com/maven2/"); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement { repositories { google(); maven("https://maven-central.storage-download.googleapis.com/maven2/"); mavenCentral() } }
rootProject.name = "NeonBites"
include(":shared", ":androidApp")
if ("apple" in gradle.startParameter.projectProperties) include(":apple")          // the iPhone part: gradle -Papple ...
