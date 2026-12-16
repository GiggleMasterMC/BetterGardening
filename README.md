# Better Gardening

<img src="src/main/resources/assets/bettergardening/icon.png" alt="Better Gardening logo, a pixel-art azalea" width="160">

Vanilla-friendly gardening improvements for flowers, trees and decorative plants. Server-side only, no new blocks or items.

Version 0.0.4 for Minecraft 26.3 with Fabric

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

**Wither roses cannot be copied.** Both players and dispensers keep their bone meal when they try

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
