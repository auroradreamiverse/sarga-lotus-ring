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
        providerClass.set("artwork.lotus.assembly.LotusShoulderPetalModel")
        libraryCoordinate.set(GradleModuleCoordinate("artwork.lotus", "lotus-ring-components-shoulder-petal-java", "1.0.0"))
        sourceRoots.pair("main", "src/main/sarga", "src/main/kotlin", GradleSourceDialect.JAVA)
        implementationLibraries.add(GradleLibraries.project(":ring:components:petal-geometry", "main"))
    }
}
