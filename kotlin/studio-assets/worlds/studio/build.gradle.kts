import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleLibraries
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleModuleCoordinate
import aurora.dreamiverse.sarga.gradle.plugin.dsl.TargetKind

plugins {
    alias(libs.plugins.sarga)
}

sarga {
    targets.register("main") {
        kind.set(TargetKind.LIBRARY)
        providerClass.set("artwork.lotus.worlds.studio.StudioWorldModel")
        libraryCoordinate.set(GradleModuleCoordinate("artwork.lotus", "lotus-studio-assets-worlds-studio-kotlin", "1.0.0"))
        implementationLibraries.add(GradleLibraries.project(":studio-assets:colour", "main"))
    }
}
