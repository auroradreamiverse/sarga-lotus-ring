# Lotus Diamond Ring

The Kotlin and Java Gradle projects each organize their authoring by asset and production owner.

| Path | Contents |
| --- | --- |
| `{kotlin,java}/ring/components/` | Ring band, petals, centre diamond, and petal geometry. |
| `{kotlin,java}/ring/assemblies/` | Lotus cup and complete ring. |
| `{kotlin,java}/studio-assets/` | Lighting, cameras, world, and presentation assets. |
| `{kotlin,java}/production/` | Product still, photoshoot, and slow turntable authoring. |
| `{kotlin,java}/project/` | Dialect entry points and project library source. |
| `shared/measurements/` | Measurements and other authored production inputs used by both dialects. |
| `shared/pipelines/` | The five shared YAML pipeline definitions. |
| `shared/storyboards/` | Design and production boards, their panel media, and the workspace catalogue. |

Open the repository root in Sarga Presentation to view the shared storyboards.

## Build and run

Use the installed Sarga SDK from either dialect root. Prepare the selected dialect after a fresh checkout and after editing shared inputs. The preparation step copies the shared files into the dialect’s ignored input directories, where the SDK expects regular files.

```sh
zsh tools/prepare-lotus-inputs.zsh kotlin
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
zsh tools/prepare-lotus-inputs.zsh java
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

The ring replay prepares the selected dialect’s shared inputs, runs the YAML selector through the installed SDK and checks the published Blender file with the registered Blender tool. Add `--print-project` after the dialect to see the selected project root. Reports go under `build/cli-replay/`.
