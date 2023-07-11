var log4jVersion = "2.11.2"
var gsonVersion = "2.8.8"

dependencies {
    api(projects.core)
    annotationProcessor(projects.core)
    annotationProcessor(libs.micronaut.inject.java)

    implementation(libs.cloud.velocity)
}

dependencies {
    api(projects.core)
    implementation("org.incendo", "cloud-velocity", Versions.cloudVersion)
}

relocate("org.incendo.cloud")
// used in cloud
relocate("io.leangen.geantyref")

relocate("org.yaml.snakeyaml")


// these dependencies are already present on the platform
provided(libs.gson)
provided(libs.velocity.api)
