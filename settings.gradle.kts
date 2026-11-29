rootProject.name = "SpicyAzisaBan"

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version("0.8.0")
}

include("common")
include("bungee")
include("velocity")
include("paper")
include("cli")
