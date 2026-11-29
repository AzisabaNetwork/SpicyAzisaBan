repositories {
    maven { url = uri("https://repo.papermc.io/repository/maven-public/") }
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.20.4-R0.1-SNAPSHOT")
    // provides the mute state sent from the proxy (S_MUTE_STATE packet)
    compileOnly("net.azisaba.azipluginmessaging:spigot:4.4.0")
}

tasks {
    shadowJar {
        archiveFileName.set("SpicyAzisaBan-Paper-${project.version}.jar")
    }
}
