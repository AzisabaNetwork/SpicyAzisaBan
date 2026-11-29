repositories {
    maven { url = uri("https://repo.papermc.io/repository/maven-public/") }
}

dependencies {
    implementation(project(":common"))
    compileOnly("com.velocitypowered:velocity-api:3.4.0-SNAPSHOT")
    // optional: sends the mute state to backend servers (paper module)
    compileOnly("net.azisaba.azipluginmessaging:api:4.4.0")
    testImplementation("com.velocitypowered:velocity-api:3.4.0-SNAPSHOT")
}

tasks {
    shadowJar {
        archiveFileName.set("SpicyAzisaBan-Velocity-${project.version}.jar")
    }
}
