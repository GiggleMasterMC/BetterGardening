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

## What the tests cover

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
