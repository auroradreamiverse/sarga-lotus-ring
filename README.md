# Lotus Diamond Ring

The root project holds the shared Gradle settings, wrapper, and project catalogue. Its submodules own the sources.

| Submodule | Source and resources |
| --- | --- |
| `lotus-ring` | Ring components, assembly, studio, and animation in `src/main/sarga`. Measurements in `src/main/resources` and pipeline definitions in `src/main/pipelines`. |
| `storyboards/art-a01-lotus-ring-design` | Technical design storyboard in `src/main/storyboards`, with Sarga declarations and image resources alongside it. |
| `storyboards/lotus-ring-production` | Production storyboard in `src/main/storyboards`, with Sarga declarations and image resources alongside it. |

Use the same source layout under `src/test` for module-specific tests and fixtures.

## Build and run

From the repository root, use the installed Sarga SDK:

```sh
cd lotus-ring
sarga run -class artwork.lotus.models.diamond.CenterDiamond
sarga run -pipeline :lotus-m1-ring
sarga run -pipeline :lotus-m1-studio-assets
sarga run -pipeline :lotus-product-studio
sarga run -pipeline :lotus-photoshoot
sarga run -pipeline :lotus-slow-turntable
```

Native runs use a reviewed Blender 5.2.3 package. Set `root`, `manifest`, and `sha256` in the machine-local `lotus-ring/blender-package.local.properties` file to select it. Generated class and pipeline results are under `lotus-ring/build/`.

| Production pipeline | Outputs under `lotus-ring/build/results/` |
| --- | --- |
| `:lotus-product-studio` | `studio/lotus_diamond_ring_product.blend` and `renders/photoshoots/lotus_diamond_ring_product_visualization.png` |
| `:lotus-photoshoot` | `studio/lotus_diamond_ring_photoshoot.blend` and eight PNGs in `renders/photoshoots/lotus_ring/` |
| `:lotus-slow-turntable` | `studio/lotus_diamond_ring_slow_turntable.blend` and `renders/animations/lotus_ring_slow_turntable.mp4` |

The YAML and Sarga sources in `lotus-ring/src/main/pipelines/` declare the same output bindings.

## Documentation

From the repository root, set `SARGA_HOME` to the SDK application contents and run `./gradlew generateDocs`. The plugin writes each module's documentation plans under its own `docs/` directory. Use `sarga docs` from the repository root to open the combined site.
