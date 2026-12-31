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

include(
    ":ring:components:band",
    ":ring:components:center-diamond",
    ":ring:components:cup-petal",
    ":ring:components:shoulder-petal",
    ":ring:components:petal-geometry",
    ":ring:assemblies:lotus-cup",
    ":ring:assemblies:complete-ring",
    ":ring:materials",
    ":studio-assets:cameras:product",
    ":studio-assets:cameras:photoshoot",
    ":studio-assets:lighting:studio:common",
    ":studio-assets:lighting:studio:v100",
    ":studio-assets:lighting:studio:v110",
    ":studio-assets:worlds:studio",
    ":studio-assets:props-and-effects:presentation",
    ":studio-assets:props-and-effects:velvet",
    ":studio-assets:colour",
    ":production:product-still",
    ":production:photoshoot",
    ":production:slow-turntable",
    ":schema-support",
)
