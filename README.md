# Lotus Diamond Ring

The Kotlin and Java Gradle projects each organize their authoring by asset and production owner.

| Path | Contents |
| --- | --- |
| `{kotlin,java}/ring/components/` | Ring band, petals, centre diamond, and petal geometry. |
| `{kotlin,java}/ring/assemblies/` | Lotus cup and complete ring. |
| `{kotlin,java}/studio-assets/` | Lighting, cameras, world, and presentation assets. |
| `{kotlin,java}/production/` | Product still, photoshoot, and slow turntable authoring. |
| `{kotlin,java}/project/` | Dialect entry points and project library source. |
| `shared/ring/` | Component measurements and the complete ring's YAML and design storyboard. |
| `shared/studio-assets/` | Studio measurements and the studio-asset YAML. |
| `shared/production/` | Production measurements and YAML under each shoot. The slow turntable owns the production storyboard. |

## Build and run

Use the installed Sarga SDK. Prepare the selected dialect after checking out or editing the source. The tool prints the external project path. Both dialects have their own run cache and output directories. Set `SARGA_LOTUS_WORKSPACE` to choose a disk or directory other than `$HOME/sarga-workspaces/lotus-ring`.

```sh
project=$(zsh tools/prepare-lotus-inputs.zsh kotlin)
sarga -C "$project" compile --target :lotus-m1-ring
sarga -C "$project" run -pipeline :lotus-m1-ring
sarga -C "$project" run -pipeline :lotus-m1-studio-assets
sarga -C "$project" run -pipeline :lotus-product-studio
sarga -C "$project" run -pipeline :lotus-photoshoot
sarga -C "$project" run -pipeline :lotus-slow-turntable
```

From the repository root, select the Java project with:

```sh
project=$(zsh tools/prepare-lotus-inputs.zsh java)
sarga -C "$project" compile --target :lotus-m1-ring
sarga -C "$project" run -pipeline :lotus-m1-ring
```

Native runs use Blender 5.2.3 registered with the active SDK. The turntable uses the SDK's Media encoder. Compile prints the saved `.splan` path. Run prints the exact paths of saved outputs. A warm run reuses those paths. Pass `--refresh` to rebuild from the selected inputs.

| Production pipeline | Published outputs |
| --- | --- |
| `:lotus-m1-ring` | `lotus-ring.blend` and the ring component assets |
| `:lotus-m1-studio-assets` | Eight studio asset `.blend` files |
| `:lotus-product-studio` | `studio/lotus_diamond_ring_product.blend` and `renders/photoshoots/lotus_diamond_ring_product_visualization.png` |
| `:lotus-photoshoot` | `studio/lotus_diamond_ring_photoshoot.blend` and eight PNGs in `renders/photoshoots/lotus_ring/` |
| `:lotus-slow-turntable` | `lotus_diamond_ring_slow_turntable.blend`, the cached PNG sequence, and a silent 12-second `lotus_ring_slow_turntable.mp4` |

## Open the storyboards

Run `zsh tools/prepare-lotus-inputs.zsh presentation` and open the printed workspace in Sarga Presentation. Use Git LFS for storyboard images.

## Replay

```sh
zsh tools/run-lotus-cli.zsh kotlin ring
zsh tools/run-lotus-cli.zsh java ring
```

The ring replay prepares the selected dialect, runs the YAML selector through the installed SDK and checks the published Blender file with the registered Blender tool. Add `--print-project` after the dialect to see the selected project root. Reports go under `cli-replay/` in the external Lotus workspace.
