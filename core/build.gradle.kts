import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    id("floodgate.generate-templates")
    id("floodgate.dependency-hash")
    id("io.micronaut.library")
}

dependencies {
    api("org.geysermc", "api", "3.0.0-SNAPSHOT")
    api(projects.api)
//    api("org.geysermc", "floodgate-legacy-api", "3.0.0-SNAPSHOT")
    api("org.geysermc.configutils", "configutils", Versions.configUtilsVersion)

    api(libs.bundles.fastutil)
    api(libs.java.websocket)
    api(libs.cloud.core)
    api(libs.snakeyaml)
    api(libs.bstats)

    api(libs.guava)

    annotationProcessor(libs.micronaut.inject)
    api(libs.micronaut.inject)
    api(libs.micronaut.context)
    api(libs.micronaut.http.client)
    api(libs.micronaut.validation)

    //todo add hibernate dependency back in core,
    // it's not possible to make it optional as the service files would be messed up
    api(projects.database)

    annotationProcessor(libs.micronaut.data.processor)
//    implementation("io.micronaut.data:micronaut-data-model")
//    implementation("jakarta.persistence:jakarta.persistence-api:2.2.3")
}

// present on all platforms
provided(libs.netty.transport)
provided(libs.netty.codec)

relocate("org.bstats")

tasks {
    templateSources {
        replaceToken("fullVersion", fullVersion())
        replaceToken("version", version)
        replaceToken("branch", branchName())
        replaceToken("buildNumber", buildNumber())
    }
    named<Jar>("jar") {
        archiveClassifier.set("")
    }
    named<ShadowJar>("shadowJar") {
        archiveClassifier.set("shaded")
    }
}