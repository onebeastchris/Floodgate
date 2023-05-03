import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

dependencies {
    api(libs.geyser.common)
    api(libs.cumulus)
    api(libs.events)
    compileOnly(libs.netty.transport)
}

tasks {
    named<Jar>("jar") {
        archiveClassifier.set("")
    }
    named<ShadowJar>("shadowJar") {
        archiveClassifier.set("shaded")
    }
}
