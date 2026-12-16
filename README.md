# Better Gardening

<img src="src/main/resources/assets/bettergardening/icon.png" alt="Better Gardening logo, a pixel-art azalea" width="160">

Vanilla-friendly gardening improvements for flowers, trees and decorative plants. Server-side only, no new blocks or items.

Version 0.0.2 for Minecraft 26.3 with Fabric

## Azaleas

![Illustration of a flowering azalea with a bent trunk and a hanging spore blossom](docs/garden-preview.png)

Face the way you want the trunk to bend and use bone meal on an azalea or a flowering azalea. Sneak to let Minecraft pick a random direction

The server uses your horizontal facing, so looking down at the plant works. Both kinds of azalea grow one block taller when you use bone meal, even while sneaking. They need an extra block of headroom. Dispensers and growth without a player keep the vanilla height and random bend

Each flowering azalea you grow has a 20% chance to hang one spore blossom under the trunk. It hangs as far out along the bend as space allows. If every spot is occupied, the tree grows without a blossom

## Flowers

Use one bone meal on a planted flower to drop a copy without breaking the original. Dispensers work too. Pink petals and wildflowers fill their block first and drop a copy once it holds four

**Wither roses cannot be copied.** Both players and dispensers keep their bone meal when they try

Golden dandelions, chorus flowers and spore blossoms can be copied. Modded flowers tagged `minecraft:flowers` work if they have an item and no bone meal behavior of their own. Leaves, saplings, crops and potted plants keep their usual behavior

## Installation

Put the JAR in the dedicated server's `mods` directory and restart it. Requires
Minecraft 26.3, Fabric Loader 0.20.1 or later and Java 25. Players can join
with their usual client

## Build and test

With JDK 25, run `./gradlew build runGameTest` on Linux or
`.\gradlew.bat build runGameTest` on Windows. The server JAR goes in
`build/libs`. Fabric's GameTest API is only needed during testing

The tests compare trunk height and direction against vanilla growth with fixed seeds. They also check clearance, rooted dirt, blossom placement, sneaking, a dispenser and a failed click followed by growth without a player

Flower tests check the item cost, drop count and original plant, including both halves of tall flowers. With Friends&Foes installed, the tests also check buttercups

[Roadmap](docs/roadmap.md) · [Changelog](CHANGELOG.md) · [Development](docs/development.md) · [Contributing](CONTRIBUTING.md)
