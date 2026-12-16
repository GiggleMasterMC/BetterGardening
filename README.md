# Better Gardening

<img src="src/main/resources/assets/bettergardening/icon.png" alt="Better Gardening logo, a pixel-art azalea" width="160">

Vanilla-friendly gardening improvements for flowers, trees and decorative plants. Server-side only, no new blocks or items.

Version 0.0.5 for Minecraft 26.3 with Fabric

## Grow one block at a time

Hold **Shift** to sneak and right-click the ground. **F** swaps your hands
with the default controls. Without sneaking, grass and moss spread as usual

| Main hand | Offhand      | Click                        | Result                                 |
| --------- | ------------ | ---------------------------- | -------------------------------------- |
| Bone meal | Empty        | Grass block                  | One tuft of short grass                |
| Bone meal | Small flower | Grass block                  | One planted copy. You keep the flower  |
| Empty     | Bone meal    | Ground touching a moss block | Only the clicked block turns into moss |

For example, aim at a grass block next to moss with bone meal in your main
hand and your offhand empty. Sneak-click for a tuft of grass. If you want
moss instead, press **F** before clicking. You can keep aiming at the same block

Each successful shortcut costs **one bone meal** in Survival. Creative keeps
the stack. Dispensers can't use these shortcuts

### Grass and flowers

Click the grass block itself. The space directly above it must be air.
Even water or an existing tuft of grass blocks planting

Hold a small flower such as a poppy in your offhand to plant one of the same
kind. The flower must qualify for [copying](#flowers) and survive on grass.
You keep the sample. The new plant appears above the block without an item drop

**Wither roses never work, even if renamed.** A tall flower, a spore blossom
or anything else that isn't an eligible small flower also blocks the shortcut.
If the spot or sample is invalid, nothing grows and you keep the bone meal

### Moss

Leave your main hand empty and click the block you want to replace. It must
share a face with a regular moss block. Above and below count. Diagonals,
moss carpets and pale moss don't

In vanilla 26.3, the following blocks work

- Grass blocks, podzol and mycelium
- Dirt, coarse dirt and rooted dirt
- Mud and muddy mangrove roots
- Stone, granite, diorite, andesite, tuff and deepslate

Only the clicked block changes. The shortcut adds no plants. If there's no
adjacent moss or something is standing in the way on mud, you keep the bone
meal. Click moss itself to spread it as usual. Cave vines keep their own
bone meal behavior

## Shears

Right-click a plant with shears to trim it. Break it with shears to harvest it as usual

| Plant | One right-click |
| --- | --- |
| Pink petals or wildflowers | Remove one flower without rotating the patch. The last flower stays |
| Tall grass | Cut either half to leave short grass |
| Large fern | Cut either half to leave a small fern |

A successful cut drops nothing and costs one durability in Survival. Creative
keeps the shears intact. Dispensers leave these plants alone

## Azaleas

![Illustration of a flowering azalea with a bent trunk and a hanging spore blossom](docs/garden-preview.png)

Face the way you want the trunk to bend and use bone meal on an azalea or a flowering azalea. Sneak to let Minecraft pick a random direction

The server uses your horizontal facing, so looking down at the plant works. Both kinds of azalea grow one block taller when you use bone meal, even while sneaking. They need an extra block of headroom. Dispensers and growth without a player keep the vanilla height and random bend

Each flowering azalea you grow has a 20% chance to hang one spore blossom under the trunk. It hangs as far out along the bend as space allows. If every spot is occupied, the tree grows without a blossom

## Flowers

Use one bone meal on a planted flower to drop a copy without breaking the original. Dispensers work too. Pink petals and wildflowers fill their block first and drop a copy once it holds four

**Wither roses cannot be copied.** Players and dispensers keep their bone meal when they try

Golden dandelions, chorus flowers and spore blossoms can be copied. Modded flowers tagged `minecraft:flowers` work if they have an item and no bone meal behavior of their own. Bone meal still works as usual on leaves, saplings, crops and potted plants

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

Sneak and use a shovel on a dirt path to turn it back into dirt. In Survival this costs one point of durability. If someone is standing on the path, the extra pixel of dirt would go through their feet. Clear the path and try again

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
