# Lotus Diamond Ring

`kotlin/` and `java/` are parallel single-module Gradle projects. Both apply the Sarga plugin at the project root and use the same layout for pipeline definitions, storyboard documents, and resources.

| Path within each project | Source and resources |
| --- | --- |
| `src/main/sarga` | Sarga sources written in the project's Kotlin or Java dialect. |
| `src/main/storyboards` | Technical design and production storyboards, with each board’s YAML, panel images, and source context. |
| `src/main/resources` | Ring measurements and other production inputs. |
| `src/main/pipelines` | YAML pipeline declarations for the ring, studio assets, stills, and turntable. |

Both projects use the same ring measurements, studio and animation inputs, and file-based storyboards. The Java project declares its source-root dialect in the Gradle configuration and the standalone project manifest. Storyboards open through the standalone Sarga Presentation host.

## Build and run

Use the installed Sarga SDK from either dialect root. The same selectors are available in both projects.

```sh
cd kotlin
sarga compile --target :lotus-m1-ring
sarga run -pipeline :lotus-m1-ring
sarga run -pipeline :lotus-m1-studio-assets
sarga run -pipeline :lotus-product-studio
sarga run -pipeline :lotus-photoshoot
sarga run -pipeline :lotus-slow-turntable
```

From the repository root, select the Java project with:

```sh
sarga -C java compile --target :lotus-m1-ring
sarga -C java run -pipeline :lotus-m1-ring
```

Native runs use Blender 5.2.3 registered with the active SDK. The turntable uses the SDK's Media encoder. Compile prints the saved `.splan` path. Run prints the exact paths of saved outputs. A warm run reuses those paths. Pass `--refresh` to rebuild from the selected inputs.

| Production pipeline | Published outputs |
| --- | --- |
| `:lotus-m1-ring` | `lotus-ring.blend` and the ring component assets |
| `:lotus-m1-studio-assets` | Eight studio asset `.blend` files |
| `:lotus-product-studio` | `studio/lotus_diamond_ring_product.blend` and `renders/photoshoots/lotus_diamond_ring_product_visualization.png` |
| `:lotus-photoshoot` | `studio/lotus_diamond_ring_photoshoot.blend` and eight PNGs in `renders/photoshoots/lotus_ring/` |
| `:lotus-slow-turntable` | `lotus_diamond_ring_slow_turntable.blend`, the cached PNG sequence, and a silent 12-second `lotus_ring_slow_turntable.mp4` |

## Replay

```sh
zsh tools/run-lotus-cli.zsh kotlin ring
zsh tools/run-lotus-cli.zsh java ring
```

The ring replay runs the YAML selector through the installed SDK and checks the published Blender file with the registered Blender tool. Add `--print-project` after the dialect to see the selected project root. Reports go under `build/cli-replay/`.
