# Better Gardening roadmap

The [README](../README.md) covers the current version. Everything below is
a proposal. The order reflects what we'd try first, with no release dates attached

Keep the mod server-side. Use existing plants, items and controls. Keep Fabric API
as a test dependency where possible. If another mod already handles an interaction,
leave it alone

## First up

### Direct Repotting

Use a different plant on a filled flower pot. The new plant goes in and the old
one goes back into your inventory. If your inventory is full, the old plant drops
beside the pot

Only swap plants with a matching potted form. Using the same plant twice costs
nothing. An empty hand still removes the plant. In Creative, swap the display
without consuming or dropping items. Dispensers leave pots alone

### Renewable Lily Pads

Use one bone meal on a lily pad to drop one more pad. The original stays on the
water. You choose where the next one goes, even if the pond is already full

Try this with dispensers facing the pad too. A miss shouldn't consume bone meal
or change the water underneath

### Renewable Ferns

Keep the usual growth from a fern to a large fern. Use one bone meal on either
half of a large fern to drop one small fern. The large fern stays put, so you
can grow another one elsewhere

Check both halves with a player and a dispenser. A blocked small fern mustn't
start dropping copies just because it can't grow

## More control over small gardens

### Compact Azaleas

Try holding shears in your offhand while using bone meal with your main hand.
Grow the shortest vanilla height for that azalea and skip the extra block.
Face the desired bend or sneak for a random one, just like a full-sized tree

Keep the flowering azalea's single 20% blossom roll. Check the shorter canopy
against walls and ceilings before placing any logs. Leave the shears intact.
Dispensers and growth without a player keep their current behavior

### Hanging Root Propagation

Use one bone meal on hanging roots to drop one copy, including from a dispenser.
Leave the roots and their support in place. This lets you spread roots across a
ceiling without introducing a new chain of root blocks

### Path Restoration

Sneak and use a shovel on a dirt path to turn that block back into dirt. Charge
one point of durability in Survival only after the change succeeds. Leave a
normal shovel click alone

Check the extra height first. If the restored block would intersect a player or
mob, leave the path alone. Dispensers don't restore paths

## Tree and ground cover experiments

### Controlled Acacia Growth

Use bone meal on an acacia sapling while facing the way the main trunk should
lean. Sneak for a random direction. Leave the secondary branch, height and leaves
to the tree generator

Test a sapling beside a wall and a failed growth attempt followed by a second
tree. The direction must apply to that one attempt only. Trees grown by
dispensers or without a player stay random

### Azalea Bee Nests

Try a 5% chance of one bee nest when a player grows an azalea within two blocks
of a planted flower. Roll once per tree, independently of the spore blossom.
Skip the nest if the entrance would be blocked or the tree already has one

Use the game's nest placement and bee population rules. Test both azalea types
with and without flowers, including compact trees. Keep dispensers and natural
growth unchanged during the experiment

### Controlled Grass Growth

Sneak and use bone meal on a grass block to grow short grass only on that block.
With a small flower in your offhand, try planting one of those flowers there
instead. Use one bone meal and keep the sample flower

Only allow flowers that already qualify for copying and can survive on that
block. Occupied space or an unsupported sample should cost nothing. Normal use
and dispensers keep the usual spread

## Before an idea ships

- Check the result, item cost and failed attempts in a dedicated server GameTest
- Try a normal client, Creative mode, both hands and a dispenser. Verify that a
  second player can't collect another copy from the same swap
- Update the [README](../README.md) and [changelog](../CHANGELOG.md) with the
  actual controls, cost, odds and exceptions. Server guides can then describe
  the installed version without guessing from this list
