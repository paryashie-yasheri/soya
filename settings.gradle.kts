pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}

rootProject.name = "soa"

include("bands")
include("grammy")
include("discovery-server")
include("config-service")
