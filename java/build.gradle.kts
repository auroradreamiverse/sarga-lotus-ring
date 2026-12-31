import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleArtifactShape
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleBuildTargetRef
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleExecutionContractRef
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleExtensions
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleInstalledExecutorOperationRef
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleInstanceSelector
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleModuleCoordinate
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleRunRole
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleToolContractRef
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleToolProfileSelection
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleToolSelection
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleToolVersionExpectation
import aurora.dreamiverse.sarga.gradle.plugin.dsl.GradleSourceDialect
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

    sourceRoots.pair("registration", "project/registration/src/main/sarga/artwork/lotus/registration", "project/registration/src/main/kotlin/artwork/lotus/registration", GradleSourceDialect.JAVA)
    sourceRoots.pair("center-diamond", "ring/components/center-diamond/src/main/sarga/artwork/lotus/models/diamond", "ring/components/center-diamond/src/main/kotlin/artwork/lotus/models/diamond", GradleSourceDialect.JAVA)
    sourceRoots.pair("ring-band", "ring/components/band/src/main/sarga/artwork/lotus/models/band", "ring/components/band/src/main/kotlin/artwork/lotus/models/band", GradleSourceDialect.JAVA)
    sourceRoots.pair("lotus-cup", "ring/assemblies/lotus-cup/src/main/sarga/artwork/lotus/models/cup", "ring/assemblies/lotus-cup/src/main/kotlin/artwork/lotus/models/cup", GradleSourceDialect.JAVA)
    sourceRoots.pair("petal-geometry", "ring/components/petal-geometry/src/main/sarga/artwork/lotus/geometry", "ring/components/petal-geometry/src/main/kotlin/artwork/lotus/geometry", GradleSourceDialect.JAVA)
    sourceRoots.pair("cup-petal", "ring/components/cup-petal/src/main/sarga/artwork/lotus/models/cuppetal", "ring/components/cup-petal/src/main/kotlin/artwork/lotus/models/cuppetal", GradleSourceDialect.JAVA)
    sourceRoots.pair("shoulder-petal", "ring/components/shoulder-petal/src/main/sarga/artwork/lotus/models/shoulderpetal", "ring/components/shoulder-petal/src/main/kotlin/artwork/lotus/models/shoulderpetal", GradleSourceDialect.JAVA)
    sourceRoots.pair("studio-world", "studio-assets/worlds/studio/src/main/sarga/artwork/lotus/worlds/studio", "studio-assets/worlds/studio/src/main/kotlin/artwork/lotus/worlds/studio", GradleSourceDialect.JAVA)
    sourceRoots.pair("studio-light-measurements", "studio-assets/lighting/studio/common/src/main/sarga/artwork/lotus/lighting/studio/common", "studio-assets/lighting/studio/common/src/main/kotlin/artwork/lotus/lighting/studio/common", GradleSourceDialect.JAVA)
    sourceRoots.pair("studio-lighting-v100", "studio-assets/lighting/studio/v100/src/main/sarga/artwork/lotus/lighting/studio/v100", "studio-assets/lighting/studio/v100/src/main/kotlin/artwork/lotus/lighting/studio/v100", GradleSourceDialect.JAVA)
    sourceRoots.pair("studio-lighting-v110", "studio-assets/lighting/studio/v110/src/main/sarga/artwork/lotus/lighting/studio/v110", "studio-assets/lighting/studio/v110/src/main/kotlin/artwork/lotus/lighting/studio/v110", GradleSourceDialect.JAVA)
    sourceRoots.pair("product-camera", "studio-assets/cameras/product/src/main/sarga/artwork/lotus/cameras/product", "studio-assets/cameras/product/src/main/kotlin/artwork/lotus/cameras/product", GradleSourceDialect.JAVA)
    sourceRoots.pair("photoshoot-cameras", "studio-assets/cameras/photoshoot/src/main/sarga/artwork/lotus/cameras/photoshoot", "studio-assets/cameras/photoshoot/src/main/kotlin/artwork/lotus/cameras/photoshoot", GradleSourceDialect.JAVA)
    sourceRoots.pair("measurement-types", "studio-assets/colour/src/main/sarga/artwork/lotus/measurements", "studio-assets/colour/src/main/kotlin/artwork/lotus/measurements", GradleSourceDialect.JAVA)
    sourceRoots.pair("ring-assembly-photoshoot", "production/photoshoot/src/main/sarga/artwork/lotus/assembly", "production/photoshoot/src/main/kotlin/artwork/lotus/assembly", GradleSourceDialect.JAVA)
    sourceRoots.pair("ring-assembly-product-still", "production/product-still/src/main/sarga/artwork/lotus/assembly", "production/product-still/src/main/kotlin/artwork/lotus/assembly", GradleSourceDialect.JAVA)
    sourceRoots.pair("ring-assembly-slow-turntable", "production/slow-turntable/src/main/sarga/artwork/lotus/assembly", "production/slow-turntable/src/main/kotlin/artwork/lotus/assembly", GradleSourceDialect.JAVA)
    sourceRoots.pair("ring-assembly-complete-ring", "ring/assemblies/complete-ring/src/main/sarga/artwork/lotus/assembly", "ring/assemblies/complete-ring/src/main/kotlin/artwork/lotus/assembly", GradleSourceDialect.JAVA)
    sourceRoots.pair("ring-assembly-lotus-cup", "ring/assemblies/lotus-cup/src/main/sarga/artwork/lotus/assembly", "ring/assemblies/lotus-cup/src/main/kotlin/artwork/lotus/assembly", GradleSourceDialect.JAVA)
    sourceRoots.pair("ring-assembly-band", "ring/components/band/src/main/sarga/artwork/lotus/assembly", "ring/components/band/src/main/kotlin/artwork/lotus/assembly", GradleSourceDialect.JAVA)
    sourceRoots.pair("ring-assembly-center-diamond", "ring/components/center-diamond/src/main/sarga/artwork/lotus/assembly", "ring/components/center-diamond/src/main/kotlin/artwork/lotus/assembly", GradleSourceDialect.JAVA)
    sourceRoots.pair("ring-assembly-cup-petal", "ring/components/cup-petal/src/main/sarga/artwork/lotus/assembly", "ring/components/cup-petal/src/main/kotlin/artwork/lotus/assembly", GradleSourceDialect.JAVA)
    sourceRoots.pair("ring-assembly-shoulder-petal", "ring/components/shoulder-petal/src/main/sarga/artwork/lotus/assembly", "ring/components/shoulder-petal/src/main/kotlin/artwork/lotus/assembly", GradleSourceDialect.JAVA)
    sourceRoots.pair("production", "project/entrypoints/src/main/sarga/artwork/lotus/production", "project/entrypoints/src/main/kotlin/artwork/lotus/production", GradleSourceDialect.JAVA)
    sourceRoots.pair("presentation-effects", "studio-assets/props-and-effects/presentation/src/main/sarga/artwork/lotus/effects/presentation", "studio-assets/props-and-effects/presentation/src/main/kotlin/artwork/lotus/effects/presentation", GradleSourceDialect.JAVA)
    sourceRoots.pair("velvet-pedestal", "studio-assets/props-and-effects/velvet/src/main/sarga/artwork/lotus/effects/velvet", "studio-assets/props-and-effects/velvet/src/main/kotlin/artwork/lotus/effects/velvet", GradleSourceDialect.JAVA)
    sourceRoots.pair("ring-materials", "ring/materials/src/main/sarga/artwork/lotus/materials/ring", "ring/materials/src/main/kotlin/artwork/lotus/materials/ring", GradleSourceDialect.JAVA)
}

sarga {
    targets.register("main") {
        kind.set(TargetKind.LIBRARY)
        validationTimeoutSeconds.set(360)
        providerClass.set("artwork.lotus.assembly.LotusRingModel")
        libraryCoordinate.set(GradleModuleCoordinate("artwork.lotus", "lotus-diamond-ring", "1.0.0"))
        useLotusSources()
    }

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
}
