# Lotus Diamond Ring

The `kotlin/` and `java/` projects each have their own ring components, assemblies, studio assets, and production libraries. Each library keeps source in `src/main/sarga/` and its measurements in `src/main/resources/measurement-sets/`.

| Path within each dialect | Contents |
| --- | --- |
| `ring/components/` | Ring band, cup petal, shoulder petal, centre diamond, and petal geometry. |
| `ring/assemblies/` | Lotus cup and complete ring. The complete ring owns the ring pipeline and design storyboard. |
| `ring/materials/` | Ring materials and their gold and diamond settings. |
| `studio-assets/` | Cameras, product and photoshoot lighting, world, and presentation assets. |
| `production/` | Product still, photoshoot, and slow turntable plans and YAML. The slow turntable owns the production storyboard. |
| `java/schema-support/` | Java schema types used by the Java libraries. |

## Compile and run

Use the installed Sarga SDK and Blender 5.2.3. Commands select either dialect directly. Replace `kotlin` with `java` to use the Java libraries.

```sh
sarga -C kotlin compile --target :center-diamond
sarga -C kotlin run --component :center-diamond
sarga -C kotlin compile --target :lotus-m1-ring
sarga -C kotlin run -pipeline :lotus-m1-ring
```

| Pipeline | Published output |
| --- | --- |
| `:lotus-m1-ring` | `build/results/assets/lotus-ring.blend` and the ring components. |
| `:lotus-m1-studio-assets` | Eight studio asset files under `build/results/studio/`. |
| `:lotus-product-studio` | The product scene and visualization PNG. |
| `:lotus-photoshoot` | The photoshoot scene and eight PNGs. |
| `:lotus-slow-turntable` | The turntable scene, frame sequence, and 12-second MP4. |

Run the selected pipeline again to reuse its cache. Use `--refresh` as a global Sarga option for a fresh run.

## Centre diamond library packaging

The library JAR contains the centre diamond classes and its JSON and YAML measurement sets. The executable plan JAR carries the code and measurement configuration required to run the component from a separate directory. Both dialects were verified with Home SDK revision `1b86794d5095`.

The declared package tasks and coordinates are:

```sh
./kotlin/gradlew -p kotlin :ring:components:center-diamond:sargaPackage__main
./java/gradlew -p java :ring:components:center-diamond:sargaPackage__main
```

The package output path is `ring/components/center-diamond/build/sarga/targets/main/library/library.jar` under each dialect. The coordinates are `artwork.lotus:lotus-ring-components-center-diamond-kotlin:1.0.0` and `artwork.lotus:lotus-ring-components-center-diamond-java:1.0.0`.


To build and run the executable plan JAR outside the checkout:

```sh
out=$(mktemp -d)
sarga -C kotlin compile --target :center-diamond --jar "$out/diamond-plan.jar"
sarga -C "$out" run -jar "$out/diamond-plan.jar"
```

Use `-C java` in the compile command to build the Java plan JAR.
