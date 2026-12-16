# Better Gardening roadmap

Too many petals in a flower bed? You should be able to snip one off and leave
the rest where you planted them. That's the scale we're aiming for

Better Gardening runs on a dedicated Fabric server with unmodified clients.
Stick to existing plants, items and controls. Keep Fabric API in the tests
where possible. The order below is a proposal, with no release dates attached

## Already in 0.0.3

The [README](../README.md) covers the controls and exceptions for Minecraft 26.3.
The [changelog](../CHANGELOG.md) lists when each feature was added

- Swap plants in a **flower pot** without breaking it. The old plant drops on
  the ground in Survival. Trying the same plant costs nothing (BG-05)
- Use **bone meal** to copy eligible flowers, lily pads and hanging roots.
  A large fern gives you a small fern. Wither roses stay excluded (BG-06)
- Sneak with a shovel to turn a **dirt path** back into dirt. If someone is
  standing on it, the path and shovel stay as they are (BG-17)
- Face the way you want an **azalea** to bend or sneak for a random bend.
  Both kinds grow one block taller when you use bone meal. A flowering azalea
  has a 20% chance to hang one spore blossom if there's room

## Try shears next

Both cuts should cost one point of durability in Survival and drop nothing.
Breaking the plant with shears should still harvest it as usual

### Petal pruning (BG-10)

Use shears on pink petals or wildflowers to thin the patch by one. Keep its
orientation. Leave the last flower alone

Check all four amounts. Bone meal already fills a patch up to four before it
drops a copy. Pruning and refilling the same patch shouldn't produce a free item

### Trimming (BG-08)

Use shears on either half of tall grass or a large fern. Leave short grass or
a small fern at the base. Check that the two halves belong together before
changing either block

## Grow one block at a time (BG-14)

**Open question.** A grass block next to moss qualifies for both actions below.
Which one should a sneak-click with bone meal trigger? Settle that before adding
either shortcut. One click should never do both

### Targeted moss growth

Sneak and use bone meal on a block that shares a face with moss. Turn just that
block into moss for one bone meal, provided vanilla moss can replace it.
Using bone meal directly on moss should still spread it as usual

### Controlled grass growth

Sneak and use bone meal on a grass block to grow short grass on that spot.
Try holding a small flower in your offhand to plant a copy there instead.
Spend one bone meal and keep the sample

The flower must qualify for copying and survive there. An occupied spot or an
unsupported sample should cost nothing. Normal use and dispensers keep the usual spread

## Trees

Keep dispensers and growth without a player unchanged for all three ideas

### Compact azaleas

Hold shears in your offhand and use bone meal with your main hand. Try the shortest
vanilla height and skip the extra block. Keep the shears intact, the usual choice
of bend and the single 20% blossom roll for flowering azaleas

Check the shorter canopy against walls and ceilings before placing any logs

### Controlled acacia growth

Face the way the main trunk should lean and use bone meal on an acacia sapling.
Sneak for a random direction. Leave the secondary branch, height and leaves to
Minecraft. A failed attempt beside a wall mustn't steer the next tree

### Azalea bee nests

Try a 5% chance of one bee nest when a player grows either kind of azalea within
two blocks of a planted flower. Roll once per tree, independently of the blossom.
Skip the nest if its entrance would be blocked or the tree already has one

Use Minecraft's rules for placing and populating nests. Test both azalea
types with and without flowers nearby, including compact trees

## Ideas that still need a rule

Prefer a plant's own block state over saving every trimmed position. Check what
vanilla already handles before adding a new use for a tool

| Idea | Open question |
| --- | --- |
| BG-07, BG-08 Growth limits | Can vines, bamboo or saplings keep their height like sheared kelp? |
| BG-09 Transplanting | Which plants are awkward to move? Can both halves come back as one item? |
| BG-11 Soil tags | Will the plant survive a neighbor update and look right on a vanilla client? |
| BG-12 Toggle azalea blooms | What should it cost? Bone meal already grows the tree |
| BG-13 Rotate a patch | Which plants store a direction we can change without losing density? |
| BG-15 Trim hedges | How should shaping leaves affect decay, drops and the next cut? |
| BG-16 Guide vines | Can a vine attach to a fence or wall and still look right on the client? |
| BG-17 Paths and beds | Which other soil change needs a way back? Which tool should do it? |
| BG-18 Compost and watering | What can a bucket or composter do without tracking soil moisture? |

## Set aside for now

- BG-19 and BG-20 cover multi-plant pots, window boxes and custom plant shapes
  or colors. They need a convincing vanilla view first. Any resource pack would
  have to be optional
- BG-21 covers seasonal blooms. A world calendar and saved garden state would be
  a lot to maintain for a flower bed
- BG-22 covers planting patterns. We'd need a small radius, an item cost per plant
  and a permission check at every position

## Before a change ships

**The multiplayer check is still open (BG-04)**. Try two vanilla clients on a
dedicated server with a claim mod. Check both sides of a claim boundary and
record the versions tested. A denied action must leave plants, drops and tools alone

- Cover the result, cost and failed attempt in a
  [GameTest](development.md#what-the-tests-cover). Check both hands, Creative,
  dispensers and simultaneous clicks where they apply. Two players swapping
  the same plant should only get one copy of the original (BG-03)
- Record the controls, costs, exceptions and odds in the README and changelog
  so server guides can describe the installed version (BG-01)
- Keep work local to the click or growth event. Leave unrelated actions to
  vanilla and other mods. Skip scans and timers. Use the existing
  [benchmark](development.md#compare-interaction-costs) if a frequent action looks slow (BG-02)
