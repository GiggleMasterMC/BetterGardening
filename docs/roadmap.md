# Better Gardening roadmap

The [README](../README.md) covers the current version. Everything below is
a proposal. The order reflects what we'd try first, with no release dates attached

## What counts as Vanilla Plus?

If you overshoot with bone meal, you should be able to fix one spot in the garden
without digging up the whole bed. That's the scale we're aiming for

- Use existing plants, tools and controls. No new items, menus or progression
- Keep ordinary planting, harvesting and natural growth intact. If vanilla or
  another mod already handles a click, leave it alone
- Run only when someone uses a tool or grows a plant. No garden scans or timers
- Keep the mod server-side and Fabric API a test dependency where possible

## Trees

### Compact Azaleas

Try holding shears in your offhand while using bone meal with your main hand.
Grow the shortest vanilla height for that azalea and skip the extra block.
Face the desired bend or sneak for a random one, just like a full-sized tree

Keep the flowering azalea's single 20% blossom roll. Check the shorter canopy
against walls and ceilings before placing any logs. Leave the shears intact.
Dispensers and growth without a player keep their current behavior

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

## Ground cover

### Trimming

Use shears on either half of tall grass or a large fern to cut it back to short
grass or a small fern. Leave the lower plant in place and drop nothing. Breaking
the plant with shears still harvests it as usual

Check that both halves match before changing either block. One cut should cost
one point of durability in Survival, even when you click the top half

### Petal Pruning

Use shears on pink petals or wildflowers to thin the patch by one. Keep its
orientation and leave the last flower alone. You can still break the patch to
harvest it

Check all four amounts. Only a successful cut should wear the shears. No drops
from pruning, so adding and trimming petals can't produce extra items

### Targeted Moss Growth

Sneak and use bone meal on a block next to moss to turn just that block into
moss. Try this first on a garden path where one stray block of moss would
ruin the pattern

Require a shared face with a moss block and a target vanilla moss can replace.
Spend one bone meal on success. Leave neighboring blocks alone and keep the
usual spread when using bone meal directly on moss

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
