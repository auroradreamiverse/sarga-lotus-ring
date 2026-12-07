# Lotus Diamond Ring

`kotlin/` and `java/` are parallel single-module Gradle projects. Both apply the Sarga plugin at the project root and use the same layout for pipeline definitions, storyboard documents, and resources.

| Path within each project | Source and resources |
| --- | --- |
| `src/main/sarga` | Sarga sources written in the project's Kotlin or Java dialect. |
| `src/main/storyboards` | Technical design and production storyboards, with each board’s YAML, panel images, and source context. |
| `src/main/resources` | Ring measurements and other production inputs. |
| `src/main/pipelines` | Ring and studio pipeline declarations. |

Both projects use the same ring measurements, studio and animation inputs, and file-based storyboards. The Java project declares its source-root dialect in the Gradle configuration and the standalone project manifest. Storyboards open through the standalone Sarga Presentation host.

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

From the repository root, compile and run the Java ring plan with:

```sh
cd java
sarga compile src/main/sarga --dialect java --output build/java-plans
sarga run build/java-plans/lotus-ring-assembly-direct.splan
```

Native runs use a reviewed Blender 5.2.3 package. Register Blender for the active Sarga SDK. Set `root`, `manifest`, and `sha256` in `blender-package.local.properties` in the project directory for the declared pipeline and replay operations. Generated classes, plans, and results stay under that project's `build/` directory.

| Production pipeline | Outputs under `kotlin/build/results/` |
| --- | --- |
| `:lotus-product-studio` | `studio/lotus_diamond_ring_product.blend` and `renders/photoshoots/lotus_diamond_ring_product_visualization.png` |
| `:lotus-photoshoot` | `studio/lotus_diamond_ring_photoshoot.blend` and eight PNGs in `renders/photoshoots/lotus_ring/` |
| `:lotus-slow-turntable` | `studio/lotus_diamond_ring_slow_turntable.blend` and `renders/animations/lotus_ring_slow_turntable.mp4` |

The YAML and Sarga sources in `kotlin/src/main/pipelines/` declare the same output bindings.

## Replay

```sh
zsh tools/run-lotus-cli.zsh kotlin --sdk "$HOME/.local/bin/sarga"
zsh tools/run-lotus-cli.zsh java --sdk "$HOME/.local/bin/sarga"
```

The replay selects the requested dialect, compiles its sources, and exercises the saved plans, plan archives, and ring and studio pipelines. Add `--print-project` after the syntax name to see the selected project root. Repository-local reports go under `build/cli-replay/`.
