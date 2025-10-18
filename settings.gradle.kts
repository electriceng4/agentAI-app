pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.pkg.jetbrains.space/kotlin/p/ksp/maven")
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "UnifiedAgentApp"

include(":app")
include(":core:model")
include(":core:db")
include(":core:search")
include(":core:time")
include(":core:util")
include(":data:ingest")
include(":data:ai")
include(":data:auth")
include(":feature:dashboard")
include(":feature:calendar")
include(":feature:inbox")
include(":feature:chat")
include(":feature:settings")
include(":feature:dev")
include(":testing:fixtures")
