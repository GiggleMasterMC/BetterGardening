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

With Friends & Foes installed in the test runtime, the flower tests also cover
its buttercup. State which other mods you ran when reporting a compatibility test
