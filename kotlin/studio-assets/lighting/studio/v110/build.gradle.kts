import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleLibraries
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleModuleCoordinate
import aurora.dreamiverse.sarga.gradle.plugin.dsl.TargetKind

plugins {
    alias(libs.plugins.sarga)
}

sarga {
    targets.register("main") {
        kind.set(TargetKind.LIBRARY)
        providerClass.set("artwork.lotus.lighting.studio.v110.PhotoshootLightingModel")
        libraryCoordinate.set(GradleModuleCoordinate("artwork.lotus", "lotus-studio-assets-lighting-studio-v110-kotlin", "1.0.0"))
        implementationLibraries.add(GradleLibraries.project(":studio-assets:lighting:studio:common", "main"))
    }
}
