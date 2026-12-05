package artwork.lotus.pipelines;

import aurora.dreamiverse.sarga.contracts.core.buffers.model.LargeSequence;
import aurora.dreamiverse.sarga.contracts.core.buffers.model.TypeRef;
import aurora.dreamiverse.sarga.contracts.execution.process.model.ToolContractRef;
import aurora.dreamiverse.sarga.libraries.components.component.model.ComponentContractRef;
import aurora.dreamiverse.sarga.orchestration.contracts.source.model.PipelineBinding;
import aurora.dreamiverse.sarga.orchestration.contracts.source.model.PipelineDocument;
import aurora.dreamiverse.sarga.orchestration.contracts.source.model.PipelineInputContract;
import aurora.dreamiverse.sarga.orchestration.contracts.source.model.PipelineNamedBinding;
import aurora.dreamiverse.sarga.orchestration.contracts.source.model.PipelineOutputPublication;
import aurora.dreamiverse.sarga.orchestration.contracts.source.model.PipelineStepRef;
import aurora.dreamiverse.sarga.orchestration.pipeline.source.authoring.PipelineAuthoring;

/**
 * Publishes the scene and eight original stills in shot order.
 * Publication preserves the original member names and destination paths in the native artifact bundle.
 */
public final class PhotoshootPipeline {
    /**
     * Keeps the declaration stateless. The pipeline host supplies the invocation used by the static getter.
     */
    private PhotoshootPipeline() {
    }

    /**
     * Declares the studio input, installed Blender contract, managed build stage, and exact file outputs.
     */
    public static PipelineDocument getPhotoshootPipeline() {
        return PipelineAuthoring.pipeline("lotus-ring-photoshoot", 1, scope -> {
            var studio = scope.input("studio",
                new PipelineInputContract.Component(
                    new ComponentContractRef.Concrete(new TypeRef("sarga.blender.workspace-plan", 2))));
            scope.tool("blender", new ToolContractRef("sarga.blender.tool", 2));

            // Bind the selected workspace and native tool to the one build stage that owns the results.
            var scene =
                scope.step("scene", new PipelineStepRef("sarga.blender.assembly.build", 1), LargeSequence.empty(),
                    LargeSequence.of(scope.bind("subject", studio),
                        new PipelineNamedBinding("blender", new PipelineBinding.Input("blender"))));
            var result = scene.output("blend");

            // Publish the blend and its original render members from this same stage result.
            scope.output("blend", result, "studio/lotus_diamond_ring_photoshoot.blend");
            scope.output("render-1", result,
                PipelineOutputPublication.of("01_wide_center_establishing.png",
                    "renders/photoshoots/lotus_ring/01_wide_center_establishing.png",
                    PipelineOutputPublication.Kind.File, true));
            scope.output("render-2", result,
                PipelineOutputPublication.of("02_wide_corner_editorial.png",
                    "renders/photoshoots/lotus_ring/02_wide_corner_editorial.png", PipelineOutputPublication.Kind.File,
                    true));
            scope.output("render-3", result,
                PipelineOutputPublication.of("03_medium_center_hero.png",
                    "renders/photoshoots/lotus_ring/03_medium_center_hero.png", PipelineOutputPublication.Kind.File,
                    true));
            scope.output("render-4", result,
                PipelineOutputPublication.of("04_medium_corner_profile.png",
                    "renders/photoshoots/lotus_ring/04_medium_corner_profile.png", PipelineOutputPublication.Kind.File,
                    true));
            scope.output("render-5", result,
                PipelineOutputPublication.of("05_top_down_velvet_composition.png",
                    "renders/photoshoots/lotus_ring/05_top_down_velvet_composition.png",
                    PipelineOutputPublication.Kind.File, true));
            scope.output("render-6", result,
                PipelineOutputPublication.of("06_low_block_edge_hero.png",
                    "renders/photoshoots/lotus_ring/06_low_block_edge_hero.png", PipelineOutputPublication.Kind.File,
                    true));
            scope.output("render-7", result,
                PipelineOutputPublication.of("07_diamond_cup_macro.png",
                    "renders/photoshoots/lotus_ring/07_diamond_cup_macro.png", PipelineOutputPublication.Kind.File,
                    true));
            scope.output("render-8", result,
                PipelineOutputPublication.of("08_lotus_shoulder_macro.png",
                    "renders/photoshoots/lotus_ring/08_lotus_shoulder_macro.png", PipelineOutputPublication.Kind.File,
                    true));
        });
    }
}
