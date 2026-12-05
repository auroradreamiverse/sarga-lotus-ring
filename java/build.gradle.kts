import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleArtifactShape
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleBuildTargetRef
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleConfigurationFormat
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleExecutionContractRef
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleExtensions
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleInstalledExecutorOperationRef
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleInstanceSelector
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleModuleCoordinate
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradlePipelineCatalogueRef
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradlePipelineSourceFormat
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradlePipelineSourceInput
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradlePipelineSourceRole
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradlePipelineSourceSelection
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradlePipelineTemplates
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleResourceRoot
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleRunRole
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleStoryboardCatalogueSelector
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleToolContractRef
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleToolProfileSelection
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleToolSelection
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleToolVersionExpectation
import aurora.dreamiverse.sarga.gradle.plugin.dsl.SargaExecutionSpec
import aurora.dreamiverse.sarga.gradle.plugin.dsl.SargaTargetSpec
import aurora.dreamiverse.sarga.gradle.plugin.dsl.TargetKind
import java.util.Properties

plugins {
    alias(libs.plugins.sarga)
}

group = "artwork.lotus"
version = "1.0.0"

fun SargaTargetSpec.useLotusSources() {
    extensions.add(GradleExtensions.project("artwork.lotus.LotusLibrary", "artwork.lotus.components", "1.0.0"))
    extensions.add(GradleExtensions.project("artwork.lotus.lighting.studio.v110.LotusPhotoshootLighting", "artwork.lotus.studio-lighting", "1.1.0"))

    sourceRoots.pair("registration", "src/main/sarga/artwork/lotus/registration", "src/main/kotlin/artwork/lotus/registration")
    sourceRoots.pair("center-diamond", "src/main/sarga/artwork/lotus/models/diamond", "src/main/kotlin/artwork/lotus/models/diamond")
    sourceRoots.pair("ring-band", "src/main/sarga/artwork/lotus/models/band", "src/main/kotlin/artwork/lotus/models/band")
    sourceRoots.pair("lotus-cup", "src/main/sarga/artwork/lotus/models/cup", "src/main/kotlin/artwork/lotus/models/cup")
    sourceRoots.pair("petal-geometry", "src/main/sarga/artwork/lotus/geometry", "src/main/kotlin/artwork/lotus/geometry")
    sourceRoots.pair("cup-petal", "src/main/sarga/artwork/lotus/models/cuppetal", "src/main/kotlin/artwork/lotus/models/cuppetal")
    sourceRoots.pair("shoulder-petal", "src/main/sarga/artwork/lotus/models/shoulderpetal", "src/main/kotlin/artwork/lotus/models/shoulderpetal")
    sourceRoots.pair("studio-world", "src/main/sarga/artwork/lotus/worlds/studio", "src/main/kotlin/artwork/lotus/worlds/studio")
    sourceRoots.pair("studio-light-measurements", "src/main/sarga/artwork/lotus/lighting/studio/common", "src/main/kotlin/artwork/lotus/lighting/studio/common")
    sourceRoots.pair("studio-lighting-v100", "src/main/sarga/artwork/lotus/lighting/studio/v100", "src/main/kotlin/artwork/lotus/lighting/studio/v100")
    sourceRoots.pair("studio-lighting-v110", "src/main/sarga/artwork/lotus/lighting/studio/v110", "src/main/kotlin/artwork/lotus/lighting/studio/v110")
    sourceRoots.pair("product-camera", "src/main/sarga/artwork/lotus/cameras/product", "src/main/kotlin/artwork/lotus/cameras/product")
    sourceRoots.pair("photoshoot-cameras", "src/main/sarga/artwork/lotus/cameras/photoshoot", "src/main/kotlin/artwork/lotus/cameras/photoshoot")
    sourceRoots.pair("measurement-types", "src/main/sarga/artwork/lotus/measurements", "src/main/kotlin/artwork/lotus/measurements")
    sourceRoots.pair("ring-assembly", "src/main/sarga/artwork/lotus/assembly", "src/main/kotlin/artwork/lotus/assembly")
    sourceRoots.pair("production", "src/main/sarga/artwork/lotus/production", "src/main/kotlin/artwork/lotus/production")
    sourceRoots.pair("presentation-effects", "src/main/sarga/artwork/lotus/effects/presentation", "src/main/kotlin/artwork/lotus/effects/presentation")
    sourceRoots.pair("velvet-pedestal", "src/main/sarga/artwork/lotus/effects/velvet", "src/main/kotlin/artwork/lotus/effects/velvet")
    sourceRoots.pair("ring-materials", "src/main/sarga/artwork/lotus/materials/ring", "src/main/kotlin/artwork/lotus/materials/ring")
}

sarga {
    targets.register("main") {
        kind.set(TargetKind.LIBRARY)
        validationTimeoutSeconds.set(360)
        providerClass.set("artwork.lotus.assembly.LotusRingModel")
        libraryCoordinate.set(GradleModuleCoordinate("artwork.lotus", "lotus-diamond-ring", "1.0.0"))
        useLotusSources()
    }

    fun storyboard(target: String, alias: String, provider: String) {
        targets.register(target) {
            kind.set(TargetKind.LIBRARY)
            validationTimeoutSeconds.set(480)
            providerClass.set("artwork.lotus.storyboards.$provider")
            libraryCoordinate.set(GradleModuleCoordinate("artwork.lotus.storyboards", target, "1.0.0"))
            sourceRoots.pair("storyboards", "src/main/sarga/artwork/lotus/storyboards", "src/main/kotlin/artwork/lotus/storyboards")
            val sources = GradleResourceRoot("board-sources", "src/main/storyboards")
            resourceRoots.root(sources.id, sources.path)
            storyboardCatalogues.add(GradleStoryboardCatalogueSelector(
                alias, sources.id, "$target/library.yaml", GradleConfigurationFormat.YAML, projectResourceRoot = sources,
            ))
        }
    }

    storyboard("art-a01-lotus-ring-design", "design", "LotusDesignStoryboard")
    storyboard("lotus-ring-production", "production", "LotusProductionStoryboard")

    val modulePath = project.path
    val components = GradleBuildTargetRef(modulePath, "main")
    val ringWorkspace = "ring-workspace"
    val toolProperties = layout.projectDirectory.file("blender-package.local.properties").asFile
    val blenderPackage = if (toolProperties.isFile) {
        val tool = Properties().apply { toolProperties.reader().use { load(it) } }
        GradleToolSelection.ExplicitPackage(
            tool.getProperty("root"), tool.getProperty("manifest"), tool.getProperty("sha256"))
    } else {
        GradleToolSelection.InstalledPackage("blender-5-2-3")
    }
    val blender = GradleToolProfileSelection(
        GradleToolContractRef("sarga.blender.tool", 2), blenderPackage, null,
        GradleToolVersionExpectation.Exact("5.2.3"), emptyList())

    pipelines.register("lotus-m1-ring") {
        codeTarget.set(components)
        template.set(GradlePipelineTemplates.installed("sarga.pipelines.blender", "sarga.blender.assembly.build", 1))
        planningTimeoutSeconds.set(1_800)
        models.register("lotus") { target.set(components) }
        bindings.component("subject", "lotus", ringWorkspace)
        bindings.tool("blender", "lotus", blender)
    }

    fun SargaExecutionSpec.blenderWorkspace(target: GradleBuildTargetRef, modelId: String, role: GradleRunRole) {
        runRole.set(role)
        modelTarget.set(target)
        instance.set(GradleInstanceSelector(modelId, ringWorkspace))
        installedOperation.set(GradleInstalledExecutorOperationRef("sarga.blender", "workspace.workspace-plan.build", 1))
        toolProfile.set(blender)
        outputs.declare("blend", GradleExecutionContractRef<Unit>(
            "sarga.blender.workspace-blend", 2, GradleArtifactShape.DIRECTORY,
        ))
    }

    executions.register("lotus-ring-assembly-direct") {
        blenderWorkspace(components, "lotus-complete-ring", GradleRunRole.ASSEMBLY)
    }

    val componentModels = mapOf(
        "band" to "LotusBandModel",
        "cup-petal" to "LotusCupPetalModel",
        "shoulder-petal" to "LotusShoulderPetalModel",
        "center-diamond" to "LotusDiamondModel",
        "cup" to "LotusCupModel",
    )
    for ((part, provider) in componentModels) {
        val targetName = "component-$part"
        targets.register(targetName) {
            kind.set(TargetKind.MODEL)
            validationTimeoutSeconds.set(360)
            providerClass.set("artwork.lotus.assembly.$provider")
            useLotusSources()
        }
        executions.register(part) {
            blenderWorkspace(GradleBuildTargetRef(modulePath, targetName), "lotus-$part", GradleRunRole.COMPONENT)
        }
    }

    pipelines.register("lotus-m1-studio-assets") {
        planningTimeoutSeconds.set(1_800)
        models.register("lotus") { target.set(components) }
        bindings.tool("blender", "lotus", blender)
        val configurations = mapOf(
            "cup-petal-json" to "cup-petal/petal-geometry/cup-petal-measurements.json",
            "cup-petal-yaml" to "cup-petal/petal-geometry/cup-petal-measurements.yaml",
            "product-lighting" to "studio-lighting/product-studio/product-studio-lights.json",
            "photoshoot-lighting" to "studio-lighting/photoshoot-studio/photoshoot-studio-lights.json",
            "product-camera" to "product-camera/hero-framing/hero-camera-settings.json",
            "photoshoot-cameras" to "photoshoot-cameras/multi-shot-framing/photoshoot-camera-settings.json",
            "studio-world" to "studio-world/background-and-reflections/studio-world-settings.json",
            "jewelry-presentation" to "jewelry-presentation/floor-and-accent/presentation-settings.json",
        )
        source.set(GradlePipelineSourceSelection(
            format = GradlePipelineSourceFormat.YAML,
            projectRelativePath = "src/main/pipelines/lotus-m1-studio-assets.yaml",
            catalogues = listOf(GradlePipelineCatalogueRef("sarga.pipelines.blender", "sarga.blender.standard", 1)),
            inputs = configurations.map { (alias, path) ->
                GradlePipelineSourceInput(alias, GradlePipelineSourceRole.CONFIGURATION,
                    "src/main/resources/measurement-sets/$path")
            },
        ))
    }
}
