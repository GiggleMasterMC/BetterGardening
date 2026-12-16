package io.github.gigglemastermc.bettergardening;

import static io.github.gigglemastermc.bettergardening.GameTestInteractions.player;
import static io.github.gigglemastermc.bettergardening.GameTestInteractions.use;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FlowerBedBlock;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

public final class ShearsGameTests {
    private static final BlockPos BASE = new BlockPos(3, 2, 3);

    @GameTest
    public void pruningKeepsTheFacingAndLastFlower(GameTestHelper helper) {
        helper.setBlock(BASE.below(), Blocks.DIRT);
        var gardener = player(helper, GameType.SURVIVAL);
        for (var flower : List.of(Blocks.PINK_PETALS, Blocks.WILDFLOWERS)) {
            var patch = flower.defaultBlockState().setValue(FlowerBedBlock.FACING, Direction.WEST);
            helper.setBlock(BASE, patch.setValue(FlowerBedBlock.AMOUNT, 4));
            var shears = new ItemStack(Items.SHEARS);
            for (int left = 3; left >= 1; left--) {
                use(helper, gardener, MAIN_HAND, shears, BASE);
                helper.assertBlockState(BASE, patch.setValue(FlowerBedBlock.AMOUNT, left));
                helper.assertValueEqual(shears.getDamageValue(), 4 - left, "One cut per use");
            }
            var result = use(helper, gardener, MAIN_HAND, shears, BASE);
            helper.assertFalse(result.consumesAction(), "Leave the last flower alone");
            helper.assertBlockState(BASE, patch.setValue(FlowerBedBlock.AMOUNT, 1));
            helper.assertValueEqual(shears.getDamageValue(), 3, "The last flower costs nothing");

            var meal = new ItemStack(Items.BONE_MEAL, 4);
            for (int count = 2; count <= 4; count++) {
                use(helper, gardener, MAIN_HAND, meal, BASE);
                helper.assertBlockState(BASE, patch.setValue(FlowerBedBlock.AMOUNT, count));
            }
            helper.assertValueEqual(meal.getCount(), 1, "Refilling costs three bone meal");
            helper.assertEntityNotPresent(EntityTypes.ITEM);
        }
        helper.succeed();
    }

    @GameTest
    public void eitherHalfTrimsToOneShortPlant(GameTestHelper helper) {
        var gardener = player(helper, GameType.SURVIVAL);
        var second = player(helper, GameType.SURVIVAL);
        var spare = new ItemStack(Items.SHEARS);
        for (var tall : List.of(Blocks.TALL_GRASS, Blocks.LARGE_FERN)) {
            var trimmed = tall == Blocks.TALL_GRASS ? Blocks.SHORT_GRASS : Blocks.FERN;
            for (var target : List.of(BASE, BASE.above())) {
                plant(helper, tall);
                var shears = new ItemStack(Items.SHEARS);
                use(helper, gardener, OFF_HAND, shears, target);
                helper.assertBlockPresent(trimmed, BASE);
                helper.assertBlockPresent(Blocks.AIR, BASE.above());
                helper.assertValueEqual(shears.getDamageValue(), 1, "One cut for both halves");
                var otherHalf = target.equals(BASE) ? BASE.above() : BASE;
                use(helper, second, MAIN_HAND, spare, otherHalf);
                helper.assertValueEqual(spare.getDamageValue(), 0, "Already trimmed");
                helper.assertBlockPresent(trimmed, BASE);
            }
        }
        helper.assertEntityNotPresent(EntityTypes.ITEM);
        helper.succeed();
    }

    @GameTest
    public void creativePruningAndTrimmingKeepTheShears(GameTestHelper helper) {
        var gardener = player(helper, GameType.CREATIVE);
        var shears = new ItemStack(Items.SHEARS);
        helper.setBlock(BASE.below(), Blocks.DIRT);
        var pair = Blocks.PINK_PETALS.defaultBlockState().setValue(FlowerBedBlock.AMOUNT, 2);
        helper.setBlock(BASE, pair);
        use(helper, gardener, OFF_HAND, shears, BASE);
        helper.assertBlockProperty(BASE, FlowerBedBlock.AMOUNT, 1);
        plant(helper, Blocks.LARGE_FERN);
        use(helper, gardener, MAIN_HAND, shears, BASE.above());
        helper.assertBlockPresent(Blocks.FERN, BASE);
        helper.assertBlockPresent(Blocks.AIR, BASE.above());
        helper.assertValueEqual(shears.getDamageValue(), 0, "Creative shears");
        helper.assertEntityNotPresent(EntityTypes.ITEM);
        helper.succeed();
    }

    @GameTest
    public void mismatchedHalvesAndTallFlowersStayPut(GameTestHelper helper) {
        var gardener = player(helper, GameType.SURVIVAL);
        var shears = new ItemStack(Items.SHEARS);
        plant(helper, Blocks.ROSE_BUSH);
        use(helper, gardener, MAIN_HAND, shears, BASE);
        helper.assertBlockPresent(Blocks.ROSE_BUSH, BASE);
        helper.assertBlockPresent(Blocks.ROSE_BUSH, BASE.above());

        plant(helper, Blocks.LARGE_FERN);
        var bottom = helper.getBlockState(BASE);
        // Keep invalid pairs in place long enough to check both click targets
        var grass = Blocks.TALL_GRASS.defaultBlockState()
                .setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER);
        var above = helper.absolutePos(BASE.above());
        for (var top : List.of(Blocks.STONE.defaultBlockState(), bottom, grass)) {
            helper.getLevel().setBlock(above, top, Block.UPDATE_KNOWN_SHAPE);
            use(helper, gardener, MAIN_HAND, shears, BASE);
            use(helper, gardener, MAIN_HAND, shears, BASE.above());
            helper.assertBlockState(BASE, bottom);
            helper.assertBlockState(BASE.above(), top);
        }
        helper.assertValueEqual(shears.getDamageValue(), 0, "Rejected cuts");
        helper.assertEntityNotPresent(EntityTypes.ITEM);
        helper.succeed();
    }

    @GameTest
    public void adventurePlayersNeedPermissionToUseShears(GameTestHelper helper) {
        var gardener = player(helper, GameType.ADVENTURE);
        var shears = new ItemStack(Items.SHEARS);
        plant(helper, Blocks.TALL_GRASS);
        use(helper, gardener, MAIN_HAND, shears, BASE.above());
        helper.assertBlockPresent(Blocks.TALL_GRASS, BASE);
        helper.assertBlockPresent(Blocks.TALL_GRASS, BASE.above());
        helper.assertValueEqual(shears.getDamageValue(), 0, "Denied tool use");
        helper.succeed();
    }

    @GameTest
    public void vanillaHarvestAndGrowthStopStillWork(GameTestHelper helper) {
        var gardener = player(helper, GameType.SURVIVAL);
        var shears = new ItemStack(Items.SHEARS);
        helper.setBlock(BASE.below(), Blocks.STONE);
        var kelp = Blocks.KELP.defaultBlockState().setValue(GrowingPlantHeadBlock.AGE, 0);
        helper.setBlock(BASE, kelp);
        use(helper, gardener, MAIN_HAND, shears, BASE);
        helper.assertBlockProperty(BASE, GrowingPlantHeadBlock.AGE, GrowingPlantHeadBlock.MAX_AGE);
        helper.assertValueEqual(shears.getDamageValue(), 1, "Vanilla kelp cut");

        plant(helper, Blocks.LARGE_FERN);
        helper.assertTrue(gardener.gameMode.destroyBlock(helper.absolutePos(BASE)), "Harvest fern");
        helper.assertItemEntityCountIs(Items.FERN, BASE, 2, 2);
        helper.succeed();
    }

    private static void plant(GameTestHelper helper, Block tall) {
        helper.setBlock(BASE.below(), Blocks.DIRT);
        DoublePlantBlock.placeAt(helper.getLevel(), tall.defaultBlockState(),
                helper.absolutePos(BASE), Block.UPDATE_NONE);
    }
}
