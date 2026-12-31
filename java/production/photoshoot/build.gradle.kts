import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleLibraries
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleModuleCoordinate
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleSourceDialect
import aurora.dreamiverse.sarga.gradle.plugin.dsl.TargetKind

plugins {
    alias(libs.plugins.sarga)
}

sarga {
    targets.register("main") {
        kind.set(TargetKind.LIBRARY)
        providerClass.set("artwork.lotus.assembly.PhotoshootModel")
        libraryCoordinate.set(GradleModuleCoordinate("artwork.lotus", "lotus-production-photoshoot-java", "1.0.0"))
        sourceRoots.pair("main", "src/main/sarga", "src/main/kotlin", GradleSourceDialect.JAVA)
        implementationLibraries.add(GradleLibraries.project(":production:product-still", "main"))
    }
}
