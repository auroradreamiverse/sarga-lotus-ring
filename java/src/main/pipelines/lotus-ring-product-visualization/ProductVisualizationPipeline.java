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
 * Publishes the scene and single measured product view.
 * Publication preserves the original member names and destination paths in the native artifact bundle.
 */
public final class ProductVisualizationPipeline {
    /**
     * Keeps the declaration stateless. The pipeline host supplies the invocation used by the static getter.
     */
    private ProductVisualizationPipeline() {
    }

    /**
     * Declares the studio input, installed Blender contract, managed build stage, and exact file outputs.
     */
    public static PipelineDocument getProductVisualizationPipeline() {
        return PipelineAuthoring.pipeline("lotus-ring-product-visualization", 1, scope -> {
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
            scope.output("blend", result, "studio/lotus_diamond_ring_product.blend");
            scope.output("render-1", result,
                PipelineOutputPublication.of("lotus_diamond_ring_product_visualization.png",
                    "renders/photoshoots/lotus_diamond_ring_product_visualization.png",
                    PipelineOutputPublication.Kind.File, true));
        });
    }
}
