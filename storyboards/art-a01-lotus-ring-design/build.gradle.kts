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

sarga {
    targets.register("storyboards") {
        kind.set(TargetKind.LIBRARY)
        validationTimeoutSeconds.set(480)
        providerClass.set("artwork.lotus.storyboards.LotusDesignStoryboard")
        libraryCoordinate.set(GradleModuleCoordinate("artwork.lotus.storyboards", "art-a01-lotus-ring-design", "1.0.0"))
        val sources = GradleResourceRoot("board-sources", "src/main/storyboards")
        resourceRoots.root(sources.id, sources.path)
        storyboardCatalogues.add(GradleStoryboardCatalogueSelector(
            "design", sources.id, "library.yaml", GradleConfigurationFormat.YAML, projectResourceRoot = sources))
    }
}
