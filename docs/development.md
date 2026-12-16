# Development

Parent [Better Gardening](../README.md)

Planned Modrinth slug: `better-gardening`

Use JDK 25 and the checked-in Gradle wrapper

```sh
./gradlew build runGameTest
```

```powershell
.\gradlew.bat build runGameTest
```

The workflow runs the build and dedicated server GameTests on Linux and
Windows. Fabric API is a test dependency. The built mod is in `build/libs/`

## How the growth shortcuts work

The [controls](../README.md#grow-one-block-at-a-time) apply to sneaking players.
`DirectedGrowth` checks the hand before choosing the action. A rejected shortcut
ends the click so vanilla can't spend the bone meal on grass or water plants

- Planting targets the air above `minecraft:grass_block`. A flower sample must
  be a single-block plant in `minecraft:small_flowers`, pass the same checks as a
  [direct copy](../README.md#flowers) and yield the item the player is holding.
  Only the default block state gets planted. Item names and components stay on
  the sample
- Vanilla includes wither roses in both flower tags. `PlantPropagation` rejects
  the block and the item explicitly. Tag changes can't opt them back in
- Moss targets `minecraft:moss_replaceable`, excluding `minecraft:moss_blocks`,
  `minecraft:cave_vines` and blocks with a block entity. Only a loaded neighbor
  of type `minecraft:moss_block` can start the spread. The full block must fit

## What the tests cover

- Swapping hands on the same grass block selects short grass or moss. Moss needs
  a shared face in one of six directions. A diagonal neighbor doesn't count
- Planting keeps the flower sample. A second player can't overwrite the plant.
  Water and invalid samples block the shortcut without triggering random growth
- Players and dispensers can't copy planted or potted wither roses. Even a
  renamed rose fails as a sample. Changing the ground under a rose adds no drops
- Adventure rules apply to both hands. Moss can't grow through a chicken's feet on mud
- Ordinary grass growth and direct use on moss still consume bone meal.
  Creative keeps its stack and a dispenser can't turn stone into moss

- Pruning keeps the patch facing the same way and stops at one flower. Refilling
  the patch with bone meal produces no extra drops
- Cutting either half of tall grass or a large fern costs one use in Survival.
  A second player clicking the other half has nothing left to cut
- Mismatched halves and tall flowers stay put. Creative keeps tool durability,
  Adventure restrictions still apply and dispensers leave the plants alone
- Shears still stop kelp growth and harvesting a large fern still drops two ferns
- Both azalea types follow the player's direction and grow one block taller
- Sneaking picks a random bend. Dispensers and growth without a player use the usual height
- A blocked attempt leaves the plant intact and cannot affect the next tree
- A spore blossom fits below a flowering azalea's bend without replacing blocks
- Copying consumes one bone meal and leaves the original flower in place
- The top and bottom halves of tall flowers each produce one copy per use
- A Survival swap drops the old plant once, even when two players try the same swap
- Creative swaps, identical plants, empty pots and empty hands keep the expected item counts
- Bone meal leaves lily pads, waterlogged roots and both halves of a large fern intact
- A blocked fern and a dispenser aimed above water keep their bone meal
- Dispensers use their normal slots and cannot repot plants or restore paths
- A shovel restores a path only when sneaking and the new block fits. A chicken on the path blocks the change without costing durability

With Friends & Foes installed in the test runtime, the flower tests also cover
its buttercup. State which other mods you ran when reporting a compatibility test

## Compare interaction costs

Run the [benchmark](../benchmarks/GardenBenchmark.java) separately from the
normal build. It starts five fresh JVMs per server and rotates the starting order

```sh
./gradlew -I benchmarks/run.gradle benchmark
```

```powershell
.\gradlew.bat -I benchmarks/run.gradle benchmark
```

Vanilla runs Minecraft's GameTest server from the server bundle cached by Loom.
The Fabric runs share the same loader and GameTest modules. Compare `gardening`
with `fabric` to isolate the cost of the built JAR. To include a second JAR,
add `"-Pcandidate=build/benchmarks/candidate.jar"` to the command

Each row in `build/benchmarks/runner/results.csv` reports median nanoseconds
and bytes allocated on the server thread per operation. Each JVM measures
15 batches after warmup. The logs next to the CSV show each run. Use
`-Pruns=1` for a smoke test and an odd number of runs for comparisons

The `_crop` rows call `growCrop` directly. The `_click` rows also include
the item handler. Neither measures network traffic or a whole server tick

Runs with Better Gardening also measure three actions that vanilla doesn't provide

- `large_fern` drops one small fern
- `creative_pot` swaps one plant in Creative mode
- `path_pair` restores a path to dirt and flattens it again, counting both clicks as one round trip

The runner checks that each server repeats the same operations across runs.
If you supply a candidate, both JARs must cover the same actions, including every baseline case
