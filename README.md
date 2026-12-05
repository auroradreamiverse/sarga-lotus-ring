# Lotus Diamond Ring

`kotlin/` and `java/` are parallel single-module Gradle projects. Both apply the Sarga plugin at the project root and use the same layout for pipeline definitions, storyboard documents, and resources.

| Path within each project | Source and resources |
| --- | --- |
| `src/main/sarga` | Sarga sources written in the project's Kotlin or Java dialect. |
| `src/main/storyboards` | Technical design and production storyboard catalogues and authored JSON/YAML documents. |
| `src/main/resources` | Ring measurements and storyboard media. |
| `src/main/pipelines` | Ring and studio pipeline declarations. |

The Kotlin project provides the ring, studio, animation, and both storyboard library targets. The Java project shares its authored inputs. The Java source port uses the Sarga Java authoring branch. Build and render qualification for that dialect is pending SDK support.

## Build and run

From the repository root, use the installed Sarga SDK:

```sh
cd kotlin
sarga run -class artwork.lotus.models.diamond.CenterDiamond
sarga run -pipeline :lotus-m1-ring
sarga run -pipeline :lotus-m1-studio-assets
sarga run -pipeline :lotus-product-studio
sarga run -pipeline :lotus-photoshoot
sarga run -pipeline :lotus-slow-turntable
```

Native runs use a reviewed Blender 5.2.3 package. Set `root`, `manifest`, and `sha256` in `kotlin/blender-package.local.properties`. Generated classes and pipeline results are under `kotlin/build/`.

| Production pipeline | Outputs under `kotlin/build/results/` |
| --- | --- |
| `:lotus-product-studio` | `studio/lotus_diamond_ring_product.blend` and `renders/photoshoots/lotus_diamond_ring_product_visualization.png` |
| `:lotus-photoshoot` | `studio/lotus_diamond_ring_photoshoot.blend` and eight PNGs in `renders/photoshoots/lotus_ring/` |
| `:lotus-slow-turntable` | `studio/lotus_diamond_ring_slow_turntable.blend` and `renders/animations/lotus_ring_slow_turntable.mp4` |

The YAML and Sarga sources in `kotlin/src/main/pipelines/` declare the same output bindings.

## Replay

```sh
zsh tools/run-lotus-cli.zsh kotlin
```

The Kotlin replay exercises the ring, studio, and storyboard cases. Add `--print-project` after the syntax name to see the selected project root. Repository-local reports go under `build/cli-replay/`.
