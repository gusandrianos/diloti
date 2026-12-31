pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Diloti"
include(":app")
include(":core:game:api")
include(":core:game:impl")
include(":core:game:testing")
include(":core:navigation")
include(":core:ui")
include(":feature:game_details:api")
include(":feature:game_details:impl")
include(":feature:home:api")
include(":feature:home:impl")
include(":feature:match:api")
include(":feature:match:impl")
include(":feature:new_match:api")
include(":feature:new_match:impl")
include(":feature:round_entry:api")
include(":feature:round_entry:impl")
include(":feature:transfer:api")
include(":feature:transfer:impl")
