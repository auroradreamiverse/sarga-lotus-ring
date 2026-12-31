import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleModuleCoordinate
import aurora.dreamiverse.sarga.gradle.plugin.dsl.TargetKind

plugins {
    alias(libs.plugins.sarga)
}

sarga {
    targets.register("main") {
        kind.set(TargetKind.LIBRARY)
        providerClass.set("artwork.lotus.assembly.LotusRingModel")
        libraryCoordinate.set(GradleModuleCoordinate("artwork.lotus", "lotus-ring-assemblies-complete-ring-kotlin", "1.0.0"))
    }
}
