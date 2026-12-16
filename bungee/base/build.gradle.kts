plugins {
    id("floodgate.shadow-conventions")
    id("floodgate.publish-conventions")
}

dependencies {
    api(projects.coreNetty4)
    annotationProcessor(projects.coreNetty4)
    annotationProcessor(libs.micronaut.inject.java)
    compileOnlyApi(projects.isolation)

    implementation(libs.cloud.bungee)
    implementation(libs.adventure.platform.bungee)
}

relocate("net.kyori")
relocate("org.incendo.cloud")
relocate("io.leangen.geantyref") // used in cloud
// since 1.20 BungeeCord ships a SnakeYAML version that may not match ours
relocate("org.yaml.snakeyaml")

// these dependencies are already present on the platform
provided(libs.bungee.proxy, includeTransitiveDeps = false)
provided(libs.bungee.api)
provided(libs.gson)
