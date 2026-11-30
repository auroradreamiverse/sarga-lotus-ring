import aurora.dreamiverse.sarga.build.gradleplugin.dsl.GradleConfigurationFormat
import aurora.dreamiverse.sarga.build.gradleplugin.dsl.GradleModuleCoordinate
import aurora.dreamiverse.sarga.build.gradleplugin.dsl.GradleResourceRoot
import aurora.dreamiverse.sarga.build.gradleplugin.dsl.GradleStoryboardCatalogueSelector
import aurora.dreamiverse.sarga.build.gradleplugin.dsl.TargetKind

plugins {
    alias(libs.plugins.sarga)
    alias(libs.plugins.sargaDocs)
}

group = "artwork.lotus.storyboards"
version = "1.0.0"

sargaDocs {
    main.projectImage.set(layout.projectDirectory.file(
        "src/main/resources/storyboards/lotus-ring-production/1.0.0/media/product_hero_key.png",
    ))
}

sarga {
    targets.register("storyboards") {
        kind.set(TargetKind.LIBRARY)
        validationTimeoutSeconds.set(480)
        providerClass.set("artwork.lotus.storyboards.LotusProductionStoryboard")
        libraryCoordinate.set(GradleModuleCoordinate("artwork.lotus.storyboards", "lotus-ring-production", "1.0.0"))
        val sources = GradleResourceRoot("board-sources", "src/main/storyboards")
        resourceRoots.root(sources.id, sources.path)
        storyboardCatalogues.add(GradleStoryboardCatalogueSelector(
            "production", sources.id, "library.yaml", GradleConfigurationFormat.YAML, projectResourceRoot = sources))
    }
}
