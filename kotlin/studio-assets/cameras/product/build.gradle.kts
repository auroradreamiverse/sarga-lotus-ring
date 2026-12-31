import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleModuleCoordinate
import aurora.dreamiverse.sarga.gradle.plugin.dsl.TargetKind

plugins {
    alias(libs.plugins.sarga)
}

sarga {
    targets.register("main") {
        kind.set(TargetKind.LIBRARY)
        providerClass.set("artwork.lotus.cameras.product.ProductCameraModel")
        libraryCoordinate.set(GradleModuleCoordinate("artwork.lotus", "lotus-studio-assets-cameras-product-kotlin", "1.0.0"))
    }
}
