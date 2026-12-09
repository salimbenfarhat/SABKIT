pluginManagement {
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

rootProject.name = "SABKIT"

include(":sabbox")
project(":sabbox").projectDir = file("sabbox/app")

include(":sabbrain")
project(":sabbrain").projectDir = file("sabbrain/app")

include(":sabprompter")
project(":sabprompter").projectDir = file("sabprompter/app")

include(":sabnotes")
project(":sabnotes").projectDir = file("sabnotes/app")

include(":sabhome")
project(":sabhome").projectDir = file("sabhome/app")

include(":sabbudget")
project(":sabbudget").projectDir = file("sabbudget/app")

include(":sabshare")
project(":sabshare").projectDir = file("sabshare/app")
