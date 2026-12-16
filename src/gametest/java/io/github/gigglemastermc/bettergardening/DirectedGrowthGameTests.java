package io.github.gigglemastermc.bettergardening;

import static io.github.gigglemastermc.bettergardening.GameTestInteractions.player;
import static io.github.gigglemastermc.bettergardening.GameTestInteractions.use;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public final class DirectedGrowthGameTests {
    private static final BlockPos TARGET = new BlockPos(4, 3, 4);

    @GameTest
    public void swappingHandsChoosesGrassOrMossOnTheSameBlock(GameTestHelper helper) {
        helper.setBlock(TARGET, Blocks.GRASS_BLOCK);
        helper.setBlock(TARGET.west(), Blocks.MOSS_BLOCK);
        helper.setBlock(TARGET.east(), Blocks.GRASS_BLOCK);
        var gardener = sneakingPlayer(helper);
        var meal = new ItemStack(Items.BONE_MEAL, 3);

        use(helper, gardener, MAIN_HAND, meal, TARGET);
        helper.assertBlockPresent(Blocks.SHORT_GRASS, TARGET.above());
        helper.assertBlockPresent(Blocks.GRASS_BLOCK, TARGET);
        helper.assertBlockPresent(Blocks.AIR, TARGET.east().above());
        helper.assertValueEqual(meal.getCount(), 2, "One grass tuft");

        helper.setBlock(TARGET.above(), Blocks.AIR);
        gardener.setItemInHand(MAIN_HAND, ItemStack.EMPTY);
        use(helper, gardener, OFF_HAND, meal, TARGET);
        helper.assertBlockPresent(Blocks.MOSS_BLOCK, TARGET);
        helper.assertBlockPresent(Blocks.GRASS_BLOCK, TARGET.east());
        helper.assertBlockPresent(Blocks.AIR, TARGET.above());
        helper.assertBlockPresent(Blocks.AIR, TARGET.east().above());
        helper.assertValueEqual(meal.getCount(), 1, "One moss block");
        helper.assertEntityNotPresent(EntityTypes.ITEM);
        helper.succeed();
    }

    @GameTest
    public void flowerSampleSurvivesAndASecondPlayerCannotOverwriteIt(GameTestHelper helper) {
        helper.setBlock(TARGET, Blocks.GRASS_BLOCK);
        helper.setBlock(TARGET.west(), Blocks.MOSS_BLOCK);
        var first = sneakingPlayer(helper);
        var sample = new ItemStack(Items.POPPY, 2);
        first.setItemInHand(OFF_HAND, sample);
        var meal = new ItemStack(Items.BONE_MEAL, 2);
        use(helper, first, MAIN_HAND, meal, TARGET);
        helper.assertBlockPresent(Blocks.POPPY, TARGET.above());
        helper.assertBlockPresent(Blocks.GRASS_BLOCK, TARGET);
        helper.assertValueEqual(meal.getCount(), 1, "One planted flower");
        helper.assertValueEqual(sample.getCount(), 2, "Sample kept");

        var second = sneakingPlayer(helper);
        var spare = new ItemStack(Items.BONE_MEAL);
        use(helper, second, MAIN_HAND, spare, TARGET);
        helper.assertValueEqual(spare.getCount(), 1, "Occupied spot");
        helper.assertBlockPresent(Blocks.POPPY, TARGET.above());
        helper.assertEntityNotPresent(EntityTypes.ITEM);
        helper.succeed();
    }

    @GameTest
    public void witherRoseIsNeverAFlowerSample(GameTestHelper helper) {
        helper.setBlock(TARGET, Blocks.GRASS_BLOCK);
        helper.setBlock(TARGET.west(), Blocks.MOSS_BLOCK);
        for (var mode : List.of(GameType.SURVIVAL, GameType.CREATIVE)) {
            var gardener = player(helper, mode);
            gardener.setShiftKeyDown(true);
            var roses = new ItemStack(Items.WITHER_ROSE, 2);
            gardener.setItemInHand(OFF_HAND, roses);
            int before = gardener.getInventory().countItem(Items.WITHER_ROSE);
            var meal = new ItemStack(Items.BONE_MEAL, 3);
            // The vanilla small flowers tag includes wither roses, even when renamed
            for (int attempt = 0; attempt < 2; attempt++) {
                use(helper, gardener, MAIN_HAND, meal, TARGET);
                helper.assertBlockPresent(Blocks.GRASS_BLOCK, TARGET);
                helper.assertBlockPresent(Blocks.AIR, TARGET.above());
                helper.assertEntityNotPresent(EntityTypes.ITEM);
                helper.assertValueEqual(gardener.getOffhandItem().getCount(), 2, "Sample count");
                helper.assertValueEqual(gardener.getInventory().countItem(Items.WITHER_ROSE),
                        before, "No extra rose in inventory");
                helper.assertValueEqual(meal.getCount(), 3, "Rejected rose costs nothing");
                roses.set(DataComponents.CUSTOM_NAME, Component.literal("Poppy"));
            }
        }
        helper.succeed();
    }

    @GameTest
    public void mossUnderAWitherRoseCannotProduceAnotherRose(GameTestHelper helper) {
        helper.setBlock(TARGET, Blocks.GRASS_BLOCK);
        helper.setBlock(TARGET.west(), Blocks.MOSS_BLOCK);
        helper.setBlock(TARGET.above(), Blocks.WITHER_ROSE);
        var gardener = sneakingPlayer(helper);
        var meal = new ItemStack(Items.BONE_MEAL, 2);
        use(helper, gardener, OFF_HAND, meal, TARGET);
        helper.assertBlockPresent(Blocks.MOSS_BLOCK, TARGET);
        helper.assertBlockPresent(Blocks.WITHER_ROSE, TARGET.above());
        helper.assertItemEntityNotPresent(Items.WITHER_ROSE);
        helper.assertValueEqual(meal.getCount(), 1, "Only the ground changed");
        helper.succeed();
    }

    @GameTest
    public void ordinaryGrassAndDirectMossClicksStillFertilize(GameTestHelper helper) {
        var gardener = player(helper, GameType.SURVIVAL);
        var meal = new ItemStack(Items.BONE_MEAL, 3);
        helper.setBlock(TARGET, Blocks.GRASS_BLOCK);
        helper.setBlock(TARGET.west(), Blocks.MOSS_BLOCK);
        use(helper, gardener, OFF_HAND, meal, TARGET);
        helper.assertBlockPresent(Blocks.GRASS_BLOCK, TARGET);
        helper.assertValueEqual(meal.getCount(), 2, "Normal grass growth");

        gardener.setShiftKeyDown(true);
        use(helper, gardener, OFF_HAND, meal, TARGET.west());
        helper.assertBlockPresent(Blocks.MOSS_BLOCK, TARGET.west());
        helper.assertValueEqual(meal.getCount(), 1, "Normal moss growth");
        helper.succeed();
    }

    @GameTest
    public void invalidSamplesAndWaterCannotTriggerOrdinarySpread(GameTestHelper helper) {
        helper.setBlock(TARGET, Blocks.GRASS_BLOCK);
        var gardener = sneakingPlayer(helper);
        var meal = new ItemStack(Items.BONE_MEAL, 2);
        for (var item : List.of(Items.SUNFLOWER, Items.SPORE_BLOSSOM, Items.FERN, Items.STICK)) {
            gardener.setItemInHand(OFF_HAND, new ItemStack(item));
            use(helper, gardener, MAIN_HAND, meal, TARGET);
            helper.assertBlockPresent(Blocks.AIR, TARGET.above());
            helper.assertValueEqual(meal.getCount(), 2, "Rejected sample " + item);
        }

        gardener.setItemInHand(OFF_HAND, ItemStack.EMPTY);
        helper.setBlock(TARGET.above(), Blocks.WATER);
        use(helper, gardener, MAIN_HAND, meal, TARGET);
        helper.assertBlockPresent(Blocks.WATER, TARGET.above());
        helper.assertValueEqual(meal.getCount(), 2, "Blocked planting above grass");
        helper.succeed();
    }

    @GameTest
    public void mossRequiresAFaceNeighborAndReplaceableGround(GameTestHelper helper) {
        var gardener = sneakingPlayer(helper);
        var meal = new ItemStack(Items.BONE_MEAL, 8);
        helper.setBlock(TARGET, Blocks.GRASS_BLOCK);
        helper.setBlock(TARGET.north().east(), Blocks.MOSS_BLOCK);
        use(helper, gardener, OFF_HAND, meal, TARGET);
        helper.assertBlockPresent(Blocks.GRASS_BLOCK, TARGET);
        helper.assertBlockPresent(Blocks.AIR, TARGET.above());
        helper.assertValueEqual(meal.getCount(), 8, "Diagonal moss");

        helper.setBlock(TARGET, Blocks.BRICKS);
        helper.setBlock(TARGET.west(), Blocks.MOSS_BLOCK);
        use(helper, gardener, OFF_HAND, meal, TARGET);
        helper.assertBlockPresent(Blocks.BRICKS, TARGET);
        helper.assertValueEqual(meal.getCount(), 8, "Bricks");
        helper.setBlock(TARGET.west(), Blocks.AIR);

        for (var direction : Direction.values()) {
            var neighbor = TARGET.relative(direction);
            helper.setBlock(TARGET, Blocks.STONE);
            helper.setBlock(neighbor, Blocks.MOSS_BLOCK);
            use(helper, gardener, OFF_HAND, meal, TARGET);
            helper.assertBlockPresent(Blocks.MOSS_BLOCK, TARGET);
            helper.assertBlockPresent(Blocks.MOSS_BLOCK, neighbor);
            helper.setBlock(neighbor, Blocks.AIR);
        }
        helper.assertValueEqual(meal.getCount(), 2, "One bone meal per face");
        helper.succeed();
    }

    @GameTest
    public void mossShortcutNeedsSneakingAndAnEmptyMainHand(GameTestHelper helper) {
        var gardener = player(helper, GameType.SURVIVAL);
        var meal = new ItemStack(Items.BONE_MEAL, 2);
        helper.setBlock(TARGET, Blocks.DIRT);
        helper.setBlock(TARGET.north(), Blocks.MOSS_BLOCK);
        use(helper, gardener, OFF_HAND, meal, TARGET);
        helper.assertBlockPresent(Blocks.DIRT, TARGET);
        gardener.setShiftKeyDown(true);
        gardener.setItemInHand(MAIN_HAND, new ItemStack(Items.STICK));
        use(helper, gardener, OFF_HAND, meal, TARGET);
        helper.assertBlockPresent(Blocks.DIRT, TARGET);
        helper.assertValueEqual(meal.getCount(), 2, "No moss shortcut");
        helper.succeed();
    }

    @GameTest
    public void mossCannotGrowThroughFeetOnMud(GameTestHelper helper) {
        helper.setBlock(TARGET, Blocks.MUD);
        helper.setBlock(TARGET.north(), Blocks.MOSS_BLOCK);
        var mud = helper.getBlockState(TARGET);
        double height = mud.getCollisionShape(helper.getLevel(), helper.absolutePos(TARGET))
                .max(Direction.Axis.Y);
        var feet = Vec3.atBottomCenterOf(TARGET).add(0, height, 0);
        var chicken = helper.spawnWithNoFreeWill(EntityTypes.CHICKEN, feet);
        var gardener = sneakingPlayer(helper);
        var meal = new ItemStack(Items.BONE_MEAL, 2);
        use(helper, gardener, OFF_HAND, meal, TARGET);
        helper.assertBlockPresent(Blocks.MUD, TARGET);
        helper.assertValueEqual(meal.getCount(), 2, "Occupied mud");
        chicken.discard();
        use(helper, gardener, OFF_HAND, meal, TARGET);
        helper.assertBlockPresent(Blocks.MOSS_BLOCK, TARGET);
        helper.assertValueEqual(meal.getCount(), 1, "Unoccupied mud");
        helper.succeed();
    }

    @GameTest
    public void adventurePlayersCannotBypassBoneMealRestrictions(GameTestHelper helper) {
        helper.setBlock(TARGET, Blocks.GRASS_BLOCK);
        helper.setBlock(TARGET.west(), Blocks.MOSS_BLOCK);
        var gardener = player(helper, GameType.ADVENTURE);
        gardener.setShiftKeyDown(true);
        var meal = new ItemStack(Items.BONE_MEAL, 3);
        use(helper, gardener, MAIN_HAND, meal, TARGET);
        gardener.setItemInHand(MAIN_HAND, ItemStack.EMPTY);
        use(helper, gardener, OFF_HAND, meal, TARGET);
        helper.assertBlockPresent(Blocks.GRASS_BLOCK, TARGET);
        helper.assertBlockPresent(Blocks.AIR, TARGET.above());
        helper.assertValueEqual(meal.getCount(), 3, "No planting or moss");
        helper.succeed();
    }

    @GameTest
    public void creativeGrowthKeepsBoneMeal(GameTestHelper helper) {
        var gardener = player(helper, GameType.CREATIVE);
        gardener.setShiftKeyDown(true);
        var meal = new ItemStack(Items.BONE_MEAL, 2);
        helper.setBlock(TARGET, Blocks.GRASS_BLOCK);
        use(helper, gardener, MAIN_HAND, meal, TARGET);
        helper.assertBlockPresent(Blocks.SHORT_GRASS, TARGET.above());
        helper.assertValueEqual(meal.getCount(), 2, "Creative planting");
        helper.setBlock(TARGET.east(), Blocks.DIRT);
        helper.setBlock(TARGET.east(2), Blocks.MOSS_BLOCK);
        gardener.setItemInHand(MAIN_HAND, ItemStack.EMPTY);
        use(helper, gardener, OFF_HAND, meal, TARGET.east());
        helper.assertBlockPresent(Blocks.MOSS_BLOCK, TARGET.east());
        helper.assertValueEqual(meal.getCount(), 2, "Creative moss");
        helper.succeed();
    }

    private static ServerPlayer sneakingPlayer(GameTestHelper helper) {
        var player = player(helper, GameType.SURVIVAL);
        player.setShiftKeyDown(true);
        return player;
    }
}
