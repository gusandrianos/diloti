plugins {
    id("io.gitlab.arturbosch.detekt")
}

detekt {
    buildUponDefaultConfig = true
    config.setFrom("$rootDir/config/detekt/detekt.yml")
    source.setFrom("src")
}

// Only the app may see implementations. Everything else has to go through an api module.
if (path != ":app") {
    configurations.configureEach {
        dependencies.withType<ProjectDependency>().configureEach {
            check(!path.endsWith(":impl") || path == project.path) {
                "${project.path} must not depend on $path. Depend on its api module."
            }
        }
    }
}
