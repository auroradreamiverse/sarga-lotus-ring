import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleLibraries
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleModuleCoordinate
import aurora.dreamiverse.sarga.gradle.plugin.dsl.TargetKind

plugins {
    alias(libs.plugins.sarga)
}

sarga {
    targets.register("main") {
        kind.set(TargetKind.LIBRARY)
        providerClass.set("artwork.lotus.assembly.SlowTurntableModel")
        libraryCoordinate.set(GradleModuleCoordinate("artwork.lotus", "lotus-production-slow-turntable-kotlin", "1.0.0"))
        implementationLibraries.add(GradleLibraries.project(":production:product-still", "main"))
    }
}
