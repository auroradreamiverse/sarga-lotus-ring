import java.io.File
import org.gradle.api.initialization.resolve.RepositoriesMode

pluginManagement {
    repositories {
        maven {
            name = "sargaInstalled"
            url = uri(File(requireNotNull(System.getenv("SARGA_HOME")), "build-support/maven"))
            content {
                includeGroup("aurora.sarga.language")
                includeGroup("aurora.dreamiverse.sarga")
            }
        }
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven {
            name = "sargaInstalled"
            url = uri(File(requireNotNull(System.getenv("SARGA_HOME")), "build-support/maven"))
            content {
                includeGroup("aurora.sarga.language")
                includeGroup("aurora.dreamiverse.sarga")
            }
        }
    }
}
rootProject.name = "lotus-diamond-ring"
