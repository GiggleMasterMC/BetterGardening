# Better Gardening

<img src="src/main/resources/assets/bettergardening/icon.png" alt="Better Gardening logo, a pixel-art azalea" width="160">

Vanilla-friendly gardening improvements for flowers, trees and decorative plants. Server-side only, no new blocks or items.

Version 0.0.5 for Minecraft 26.3 with Fabric. This guide also ships as `README.md`
inside the server JAR. The [project page](https://github.com/GiggleMasterMC/BetterGardening)
has the illustrations and development notes

## What works in each mode

| Action | Survival | Creative | Dispenser |
| --- | --- | --- | --- |
| Grow one tuft, plant a flower sample or spread moss to one block | 1 bone meal on success | Keep the bone meal | No single-block control |
| Copy a plant | 1 bone meal per copy | Keep the bone meal and get the drop | 1 bone meal per copy |
| Grow an azalea | Taller tree, choose the bend | Same tree, keep the bone meal | Normal height and random bend, no spore blossom |
| Trim a plant or undo a path | 1 durability on success | No tool wear | Neither action works |
| Swap a potted plant | Use the new plant, drop the old one | No cost or drop | No swap |

Adventure mode still checks whether you can use the item on the target block.
The controls below use Minecraft's default key bindings

## Grow one block at a time

Hold **Shift** to sneak and right-click the ground. **F** swaps your hands.
Without sneaking, grass and moss spread as usual

| Main hand | Offhand      | Click                        | Result                                 |
| --------- | ------------ | ---------------------------- | -------------------------------------- |
| Bone meal | Empty        | Grass block                  | One tuft of short grass                |
| Bone meal | Small flower | Grass block                  | One planted copy. You keep the flower  |
| Empty     | Bone meal    | Ground touching a moss block | Only the clicked block turns into moss |

For example, aim at a grass block next to moss with bone meal in your main
hand and your offhand empty. Sneak-click for a tuft of grass. If you want
moss instead, press **F** before clicking. You can keep aiming at the same block

### Grass and flowers

Click the grass block itself. The space directly above it must be air.
Even water or an existing tuft of grass blocks planting

Hold a small flower such as a poppy in your offhand to plant one of the same
kind. The flower must qualify for [copying](#flowers) and survive on grass.
You keep the sample. The new plant appears above the block without an item drop

**Wither roses never work, even if renamed.** A tall flower, a spore blossom
or anything else that isn't an eligible small flower also blocks the shortcut.
If the spot or sample is invalid, nothing grows and you keep the bone meal.
The shortcut won't fertilize the whole area by accident

### Moss

Leave your main hand empty and click the block you want to replace. It must
share a face with a regular moss block. Above and below count. Diagonals,
moss carpets and pale moss don't

These 14 blocks can turn into moss in vanilla 26.3

- Grass blocks, podzol and mycelium
- Dirt, coarse dirt and rooted dirt
- Mud and muddy mangrove roots
- Stone, granite, diorite, andesite, tuff and deepslate

Only the clicked block changes. The shortcut adds no plants. If there's no
adjacent moss or something is standing in the way on mud, you keep the bone
meal. Click moss itself to spread it as usual. Cave vines keep their own
bone meal behavior. Putting bone meal in your offhand only selects moss when
your main hand is empty

For modpacks, the target must be in `minecraft:moss_replaceable`. Blocks with
a block entity and blocks tagged `minecraft:moss_blocks` or `minecraft:cave_vines`
are excluded. Only a regular moss block can start the spread

## Shears

Right-click a plant with shears to trim it. Break it with shears to harvest it as usual

| Plant | One right-click |
| --- | --- |
| Pink petals or wildflowers | Remove one flower without rotating the patch. The last flower stays |
| Tall grass | Cut either half to leave short grass |
| Large fern | Cut either half to leave a small fern |

Trimming drops nothing. Tall flowers stay tall, and shears can still stop kelp
growth as usual. To collect a plant, break it instead

## Azaleas

![Illustration of a flowering azalea with a bent trunk and a hanging spore blossom](docs/garden-preview.png)

Face the way you want the trunk to bend and use bone meal on an azalea or a flowering azalea. Sneak to let Minecraft pick a random direction

The server uses your horizontal facing, so looking down at the plant works. Both kinds of azalea grow one block taller when you use bone meal, even while sneaking. They need an extra block of headroom. Dispensers and growth without a player keep the vanilla height and random bend

Each flowering azalea you grow with bone meal gets one 20% chance to hang a
spore blossom. It hangs under the furthest log along the bend with air below it.
If there's no room, the tree grows without a blossom. Ordinary azaleas,
dispensers and trees that grow on their own never get this extra blossom

## Flowers

Use bone meal on the planted flower itself. The original stays in place

| Target | Result |
| --- | --- |
| Small flower, including a golden dandelion | One matching flower drops |
| Either half of a tall flower, including a pitcher plant | One whole flower drops |
| Pink petals or wildflowers | Fill the patch to four first. Each use after that drops one item |
| Spore blossom or chorus flower | One matching flower drops |
| Potted flower | Take it out and plant it first |

**Wither roses cannot be copied.** Players and dispensers keep their bone meal when they try

Modded flowers such as the Friends & Foes buttercup can work too. The block
needs the `minecraft:flowers` tag and an item to drop. The mod skips blocks
with a block entity or their own bone meal behavior, plus leaves, saplings and
crops. For planting from your offhand, the flower also needs the
`minecraft:small_flowers` tag and must be able to grow on grass

## Flower pots

Use a different plant on a filled pot to swap them. In Survival, the new plant goes in and **the old one drops on the ground**, even if you have room in your inventory

The plant has to fit in a pot. Using the same plant costs nothing. An empty hand still takes the plant out. In Creative you can try different plants without using any up or leaving a pile on the floor

## Lily pads, ferns and hanging roots

One bone meal gives you one item. Dispensers work too

| Use bone meal on | What drops | What stays |
| --- | --- | --- |
| Lily pad | One lily pad | The original pad and the water below it |
| Either half of a large fern | One small fern | Both halves of the large fern |
| Hanging roots | One hanging roots item | The roots, their support and any water in the block |

A small fern still grows into a large fern first. If the ceiling is too low, you keep the bone meal

## Dirt paths

Sneak and right-click a dirt path with a shovel in either hand. You get plain
dirt. Dirt is one pixel taller than a path, so move yourself and any mobs off
the block first. A blocked attempt leaves the path and shovel intact

## Installation

Put the JAR in the dedicated server's `mods` directory and restart it. Requires
Minecraft 26.3, Fabric Loader 0.20.1 or later and Java 25. Players can join
with their usual client

## Build and test

With JDK 25, run `./gradlew build runGameTest` on Linux or
`.\gradlew.bat build runGameTest` on Windows. The server JAR goes in
`build/libs`. Fabric's GameTest API is only needed during testing

The tests compare trunk height and direction against vanilla growth with fixed seeds. They also check clearance, rooted dirt, blossom placement, sneaking, a dispenser and a failed click followed by growth without a player

The [GameTests](docs/development.md#what-the-tests-cover) also check item costs, drops, pot swaps and blocked paths. With Friends & Foes installed, they also check buttercups

[Roadmap](docs/roadmap.md) · [Changelog](CHANGELOG.md) · [Development](docs/development.md) · [Contributing](CONTRIBUTING.md)
