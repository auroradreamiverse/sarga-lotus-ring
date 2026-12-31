import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleModuleCoordinate
import aurora.dreamiverse.sarga.gradle.plugin.dsl.TargetKind

plugins {
    alias(libs.plugins.sarga)
}

sarga {
    targets.register("main") {
        kind.set(TargetKind.LIBRARY)
        providerClass.set("artwork.lotus.lighting.studio.StudioLightSchemaModel")
        libraryCoordinate.set(GradleModuleCoordinate("artwork.lotus", "lotus-studio-assets-lighting-studio-common-kotlin", "1.0.0"))
    }
}
