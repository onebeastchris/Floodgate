dependencies {
    api("com.google.code.gson", "gson", Versions.gsonVersion)
    api("org.geysermc.cumulus", "cumulus", Versions.cumulusVersion)
    api("org.geysermc.event", "events", Versions.eventsVersion)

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
