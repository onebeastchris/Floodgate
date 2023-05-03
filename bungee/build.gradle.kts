dependencies {
    api(projects.core)
    annotationProcessor(projects.core)
    implementation(projects.isolation)

    implementation(libs.cloud.bungee)
}

relocate("net.kyori")
relocate("org.incendo.cloud")
// used in cloud
relocate("io.leangen.geantyref")
// since 1.20
relocate("org.yaml")

// these dependencies are already present on the platform
provided(libs.bungee)
provided(libs.gson)
provided(libs.guava)
provided(libs.snakeyaml)
