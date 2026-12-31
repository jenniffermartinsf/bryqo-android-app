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

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "bryqo-android-app"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

include(":app")

include(":core:domain")
include(":core:data")
include(":core:designsystem")
include(":core:scene")
include(":core:testing")

include(":feature:onboarding")
include(":feature:paywall")
include(":feature:auth")
include(":feature:valley")
include(":feature:learn")
include(":feature:lesson")
include(":feature:practice")
include(":feature:review")
include(":feature:backpack")
include(":feature:achievements")
include(":feature:profile")
include(":widget")
