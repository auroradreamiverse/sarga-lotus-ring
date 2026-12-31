import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleModuleCoordinate
import aurora.dreamiverse.sarga.gradle.plugin.dsl.TargetKind

plugins {
    alias(libs.plugins.sarga)
}

sarga {
    targets.register("main") {
        kind.set(TargetKind.LIBRARY)
        providerClass.set("artwork.lotus.geometry.PetalGeometryModel")
        libraryCoordinate.set(GradleModuleCoordinate("artwork.lotus", "lotus-ring-components-petal-geometry-kotlin", "1.0.0"))
    }
}
