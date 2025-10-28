plugins {
    id("floodgate.publish-conventions")
    id("floodgate.shadow-conventions")
}

dependencies {
    api(libs.cumulus)
    api(libs.events)
}

tasks {
    named<Jar>("jar") {
        archiveClassifier.set("")
    }
    named<ShadowJar>("shadowJar") {
        archiveClassifier.set("shaded")
    }
}
