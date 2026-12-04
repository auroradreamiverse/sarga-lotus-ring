# Lotus Diamond Ring

`kotlin/` is the established ring project. It holds the Gradle wrapper, project catalogue, and the ring and storyboard submodules. `java/` is a separate Sarga project with a compilable Java starter for the Java authoring pass.

| Submodule | Source and resources |
| --- | --- |
| `lotus-ring` | Ring components, assembly, studio, and animation in `src/main/sarga`. Measurements in `src/main/resources` and pipeline definitions in `src/main/pipelines`. |
| `storyboards/art-a01-lotus-ring-design` | Technical design storyboard in `src/main/storyboards`, with Sarga declarations and image resources alongside it. |
| `storyboards/lotus-ring-production` | Production storyboard in `src/main/storyboards`, with Sarga declarations and image resources alongside it. |

Use the same source layout under `src/test` for module-specific tests and fixtures.

## Build and run

From the repository root, use the installed Sarga SDK:

```sh
cd kotlin/lotus-ring
sarga run -class artwork.lotus.models.diamond.CenterDiamond
sarga run -pipeline :lotus-m1-ring
sarga run -pipeline :lotus-m1-studio-assets
sarga run -pipeline :lotus-product-studio
sarga run -pipeline :lotus-photoshoot
sarga run -pipeline :lotus-slow-turntable
```

Native runs use a reviewed Blender 5.2.3 package. Set `root`, `manifest`, and `sha256` in `kotlin/lotus-ring/blender-package.local.properties`. Generated classes and pipeline results are under `kotlin/lotus-ring/build/`.

| Production pipeline | Outputs under `kotlin/lotus-ring/build/results/` |
| --- | --- |
| `:lotus-product-studio` | `studio/lotus_diamond_ring_product.blend` and `renders/photoshoots/lotus_diamond_ring_product_visualization.png` |
| `:lotus-photoshoot` | `studio/lotus_diamond_ring_photoshoot.blend` and eight PNGs in `renders/photoshoots/lotus_ring/` |
| `:lotus-slow-turntable` | `studio/lotus_diamond_ring_slow_turntable.blend` and `renders/animations/lotus_ring_slow_turntable.mp4` |

The YAML and Sarga sources in `kotlin/lotus-ring/src/main/pipelines/` declare the same output bindings.

## Replay

```sh
zsh tools/run-lotus-cli.zsh kotlin
zsh tools/run-lotus-cli.zsh java
```

The Kotlin replay exercises the ring, studio and storyboard cases. The Java starter replay exercises JVM compilation cold and warm. Each selects its own project root. Add `--print-project` after the syntax name to see that root. Repository-local reports go under `build/cli-replay/`, with Java reports under `build/cli-replay/java/`.
