package io.github.gigglemastermc.bettergardening;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class AzaleaGameTests {
    private static final String PLOT = "bettergardening_test:plot";
    private static final BlockPos CENTER = new BlockPos(7, 1, 7);
    // The first bone meal attempt succeeds on this seed in 26.3
    private static final long SEED = 4096L;

    @GameTest(structure = PLOT)
    public void bothAzaleasFollowAllFourHeadings(GameTestHelper helper) {
        for (var plant : new Block[] {Blocks.AZALEA, Blocks.FLOWERING_AZALEA}) {
            var origin = plant(helper, plant);
            BoneMealItem.growCrop(new ItemStack(Items.BONE_MEAL), helper.getLevel(), origin);
            int height = topLog(helper, origin);
            for (var direction : Direction.Plane.HORIZONTAL) {
                var pos = plant(helper, plant);
                useBoneMeal(helper, pos, direction, false);
                helper.assertValueEqual(bend(helper, pos), direction, "Horizontal trunk direction");
                helper.assertValueEqual(topLog(helper, pos), height + 1, "One extra block of trunk");
                helper.assertBlockPresent(Blocks.ROOTED_DIRT, CENTER.below());
            }
        }
        helper.succeed();
    }

    @GameTest(structure = PLOT)
    public void sneakingUsesTheVanillaHeadingOnATallerTree(GameTestHelper helper) {
        var pos = plant(helper, Blocks.FLOWERING_AZALEA);
        BoneMealItem.growCrop(new ItemStack(Items.BONE_MEAL), helper.getLevel(), pos);
        int height = topLog(helper, pos);
        var direction = bend(helper, pos);

        plant(helper, Blocks.FLOWERING_AZALEA);
        useBoneMeal(helper, pos, direction, false);
        var directed = tree(helper, pos);

        plant(helper, Blocks.FLOWERING_AZALEA);
        useBoneMeal(helper, pos, direction.getOpposite(), true);
        helper.assertValueEqual(bend(helper, pos), direction, "Sneaking ignores yaw");
        helper.assertValueEqual(topLog(helper, pos), height + 1, "Sneaking keeps the extra height");
        helper.assertTrue(tree(helper, pos).equals(directed), "Different tree for the same bend");
        helper.succeed();
    }

    @GameTest(structure = PLOT)
    public void extraHeightNeedsHeadroom(GameTestHelper helper) {
        var pos = plant(helper, Blocks.FLOWERING_AZALEA);
        BoneMealItem.growCrop(new ItemStack(Items.BONE_MEAL), helper.getLevel(), pos);
        int height = topLog(helper, pos);
        // Vanilla checks one block above the last log
        var roof = CENTER.above(height + 2);
        plant(helper, Blocks.FLOWERING_AZALEA);
        helper.setBlock(roof, Blocks.STONE);
        useBoneMeal(helper, pos, Direction.WEST, false);
        helper.assertBlockPresent(Blocks.FLOWERING_AZALEA, CENTER);
        helper.assertBlockPresent(Blocks.DIRT, CENTER.below());
        helper.assertBlockPresent(Blocks.STONE, roof);
        helper.assertTrue(tree(helper, pos).size() == 3, "A failed attempt left extra blocks");
        helper.getLevel().getRandom().setSeed(SEED);
        BoneMealItem.growCrop(new ItemStack(Items.BONE_MEAL), helper.getLevel(), pos);
        helper.assertBlockPresent(Blocks.OAK_LOG, CENTER);
        helper.succeed();
    }

    @GameTest(structure = PLOT)
    public void onlyFloweringAzaleasCanHangOneBlossom(GameTestHelper helper) {
        var level = helper.getLevel();
        int blossoms = 0;
        // Replay the same successful growth rolls for both variants
        for (long seed = SEED; seed < SEED + 32; seed++) {
            var pos = plant(helper, Blocks.AZALEA);
            useBoneMeal(helper, pos, Direction.EAST, false, seed);
            var expected = tree(helper, pos);
            helper.assertBlockPresent(Blocks.OAK_LOG, CENTER);
            helper.assertFalse(expected.containsValue(Blocks.SPORE_BLOSSOM.defaultBlockState()),
                    "A plain azalea grew a spore blossom");

            plant(helper, Blocks.FLOWERING_AZALEA);
            useBoneMeal(helper, pos, Direction.EAST, false, seed);
            var actual = tree(helper, pos);
            var drops = actual.keySet().stream()
                    .filter(p -> actual.get(p).is(Blocks.SPORE_BLOSSOM)).toList();
            helper.assertTrue(drops.size() <= 1, "More than one blossom on a single tree");
            for (var drop : drops) {
                helper.assertTrue(drop.getX() > pos.getX(), "Blossom should hang under the bend");
                helper.assertTrue(level.getBlockState(drop.above()).is(Blocks.OAK_LOG), "Missing log");
                actual.remove(drop);
                blossoms++;
            }
            helper.assertTrue(actual.equals(expected), "Blossom changed the tree on seed " + seed);
        }
        helper.assertTrue(blossoms > 0 && blossoms < 32, "Expected both decorated and plain trees");
        helper.succeed();
    }

    @GameTest(structure = PLOT)
    public void oneRollPerTreeAndOnlyFreeAirBelowItsOwnLogs(GameTestHelper helper) {
        var level = helper.getLevel();
        var origin = helper.absolutePos(CENTER);
        var inner = origin.above(4).east();
        var tip = inner.east();
        var logs = Set.of(origin, inner, tip);
        for (var log : logs) {
            level.setBlockAndUpdate(log, Blocks.OAK_LOG.defaultBlockState());
        }
        level.setBlockAndUpdate(tip.east(), Blocks.OAK_LOG.defaultBlockState());
        level.setBlockAndUpdate(tip.below(), Blocks.STONE.defaultBlockState());
        var tree = new AzaleaGrowthContext(level, origin, Direction.EAST, true);
        for (int seed = 0; seed < 100; seed++) {
            level.getRandom().setSeed(seed);
            boolean expected = level.getRandom().nextInt(5) == 0;
            level.getRandom().setSeed(seed);
            tree.tryHangBlossom(logs);
            helper.assertValueEqual(level.getBlockState(inner.below()).is(Blocks.SPORE_BLOSSOM),
                    expected, "One 20% roll per tree");
            helper.assertTrue(level.getBlockState(tip.below()).is(Blocks.STONE), "Replaced a block");
            helper.assertTrue(level.isEmptyBlock(tip.east().below()), "Used a neighbor's log");
            level.removeBlock(inner.below(), false);
        }
        helper.succeed();
    }

    @GameTest(structure = PLOT)
    public void dispensersUseTheVanillaTree(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = plant(helper, Blocks.FLOWERING_AZALEA);
        BoneMealItem.growCrop(new ItemStack(Items.BONE_MEAL), level, pos);
        var vanilla = tree(helper, pos);

        plant(helper, Blocks.FLOWERING_AZALEA);
        var source = pos.north();
        var dispenser = Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.SOUTH);
        level.setBlockAndUpdate(source, dispenser);
        var entity = (DispenserBlockEntity) level.getBlockEntity(source);
        level.getRandom().setSeed(SEED);
        DispenserBlock.DISPENSER_REGISTRY.get(Items.BONE_MEAL).dispense(
                new BlockSource(level, source, dispenser, entity), new ItemStack(Items.BONE_MEAL));
        level.removeBlock(source, false);
        helper.assertTrue(tree(helper, pos).equals(vanilla), "Dispenser changed the vanilla tree");
        helper.succeed();
    }

    @GameTest(structure = PLOT)
    public void nestedGrowthRestoresTheOuterClickAfterAnException(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(CENTER);
        var outer = new AzaleaGrowthContext(level, pos, Direction.WEST, true);
        var inner = new AzaleaGrowthContext(level, pos.east(), null, false);
        var failure = new IllegalStateException("Interrupted growth");

        outer.grow(() -> {
            try {
                inner.grow(() -> {
                    helper.assertTrue(AzaleaGrowthContext.at(level, pos.east()) == inner, "Nested click");
                    helper.assertTrue(AzaleaGrowthContext.at(level, pos) == null, "Wrong origin");
                    throw failure;
                });
                helper.fail("Growth swallowed the exception");
            } catch (IllegalStateException ex) {
                helper.assertTrue(ex == failure, "Growth replaced the exception");
            }
            helper.assertTrue(AzaleaGrowthContext.at(level, pos) == outer, "Outer click was lost");
            return true;
        });
        helper.assertTrue(AzaleaGrowthContext.current(level) == null, "Outer click leaked");
        helper.succeed();
    }

    @GameTest(structure = PLOT)
    public void rejectedClickCannotSteerLaterGrowth(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = plant(helper, Blocks.AZALEA);
        var generator = level.getChunkSource().getGenerator();
        TreeGrower.AZALEA.growTree(level, generator, pos, level.getBlockState(pos), level.getRandom());
        var vanilla = tree(helper, pos);
        var opposite = bend(helper, pos).getOpposite();

        plant(helper, Blocks.AZALEA);
        level.setBlockAndUpdate(pos.above(), Blocks.STONE.defaultBlockState());
        useBoneMeal(helper, pos, opposite, false);
        helper.assertBlockPresent(Blocks.AZALEA, CENTER);
        level.removeBlock(pos.above(), false);
        level.getRandom().setSeed(SEED);
        TreeGrower.AZALEA.growTree(level, generator, pos, level.getBlockState(pos), level.getRandom());
        helper.assertTrue(tree(helper, pos).equals(vanilla), "A failed click leaked into later growth");
        helper.succeed();
    }

    private static BlockPos plant(GameTestHelper helper, Block plant) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(CENTER);
        for (var previous : tree(helper, pos).keySet()) {
            level.setBlock(previous, Blocks.AIR.defaultBlockState(), Block.UPDATE_NONE);
        }
        helper.setBlock(CENTER.below(), Blocks.DIRT);
        helper.setBlock(CENTER, plant);
        level.getRandom().setSeed(SEED);
        return pos;
    }

    private static void useBoneMeal(GameTestHelper helper, BlockPos pos, Direction facing, boolean sneak) {
        useBoneMeal(helper, pos, facing, sneak, SEED);
    }

    private static void useBoneMeal(
            GameTestHelper helper, BlockPos pos, Direction facing, boolean sneak, long seed) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setYRot(facing.toYRot());
        player.setXRot(85);
        player.setShiftKeyDown(sneak);
        var meal = new ItemStack(Items.BONE_MEAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, meal);
        var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        helper.getLevel().getRandom().setSeed(seed);
        meal.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        helper.assertTrue(AzaleaGrowthContext.current(helper.getLevel()) == null, "Growth context survived the click");
    }

    private static int topLog(GameTestHelper helper, BlockPos pos) {
        return tree(helper, pos).entrySet().stream()
                .filter(entry -> entry.getValue().is(Blocks.OAK_LOG))
                .mapToInt(entry -> entry.getKey().getY() - pos.getY())
                .max()
                .orElseThrow();
    }

    private static Direction bend(GameTestHelper helper, BlockPos pos) {
        for (var direction : Direction.Plane.HORIZONTAL) {
            for (int height = 1; height <= 7; height++) {
                if (helper.getLevel().getBlockState(pos.above(height).relative(direction)).is(Blocks.OAK_LOG)) {
                    return direction;
                }
            }
        }
        throw new AssertionError("Expected an azalea with a bent trunk");
    }

    private static Map<BlockPos, BlockState> tree(GameTestHelper helper, BlockPos pos) {
        var blocks = new HashMap<BlockPos, BlockState>();
        for (var p : BlockPos.betweenClosed(pos.offset(-6, -1, -6), pos.offset(6, 9, 6))) {
            var state = helper.getLevel().getBlockState(p);
            if (!state.isAir()) {
                blocks.put(p.immutable(), state);
            }
        }
        return blocks;
    }
}
