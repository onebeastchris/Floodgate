plugins {
  id("floodgate.publish-conventions")
  id("floodgate.generate-templates")
  id("floodgate.shadow-conventions")
}

provided(libs.bungee.api)
provided(libs.paper.api)
provided(libs.velocity.api)

// The Velocity API requires Java 21, but the universal jar has to stay compatible with Java 17.
// Only the Velocity platform loads the Velocity specific classes, and Velocity runs on Java 21+
configurations.compileClasspath {
    attributes {
        attribute(TargetJvmVersion.TARGET_JVM_VERSION_ATTRIBUTE, 21)
    }
}

// todo use an isolated class loader in the future
provided(libs.gson)

tasks {
  templateSources {
    replaceToken("branch", branchName())
  }
}
