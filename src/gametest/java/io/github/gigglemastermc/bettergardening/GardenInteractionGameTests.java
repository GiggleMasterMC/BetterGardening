package io.github.gigglemastermc.bettergardening;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class GardenInteractionGameTests {
    private static final BlockPos TARGET = new BlockPos(3, 2, 3);

    @GameTest
    public void twoPlayersCannotCollectTheSamePlant(GameTestHelper helper) {
        helper.setBlock(TARGET.below(), Blocks.STONE);
        helper.setBlock(TARGET, Blocks.POTTED_POPPY);
        var first = player(helper, GameType.SURVIVAL);
        var second = player(helper, GameType.SURVIVAL);
        var flowers = new ItemStack(Items.DANDELION, 2);
        use(helper, first, InteractionHand.MAIN_HAND, flowers);
        helper.assertBlockPresent(Blocks.POTTED_DANDELION, TARGET);
        helper.assertValueEqual(flowers.getCount(), 1, "Cost of a swap");
        helper.assertValueEqual(first.getInventory().countItem(Items.POPPY), 0,
                "Old plant goes on the ground");
        helper.assertItemEntityCountIs(Items.POPPY, TARGET, 1, 1);

        var same = new ItemStack(Items.DANDELION);
        use(helper, second, InteractionHand.MAIN_HAND, same);
        helper.assertValueEqual(same.getCount(), 1, "Repeating the swap is free");
        helper.assertBlockPresent(Blocks.POTTED_DANDELION, TARGET);
        helper.assertItemEntityCountIs(Items.POPPY, TARGET, 1, 1);
        helper.assertItemEntityNotPresent(Items.DANDELION, TARGET, 1);
        helper.assertItemEntityNotPresent(Items.FLOWER_POT, TARGET, 1);
        helper.succeed();
    }

    @GameTest
    public void emptyPotAndEmptyHandStillUseVanilla(GameTestHelper helper) {
        helper.setBlock(TARGET.below(), Blocks.STONE);
        helper.setBlock(TARGET, Blocks.FLOWER_POT);
        var player = player(helper, GameType.SURVIVAL);
        use(helper, player, InteractionHand.MAIN_HAND, new ItemStack(Items.CACTUS));
        helper.assertBlockPresent(Blocks.POTTED_CACTUS, TARGET);
        helper.assertTrue(player.getMainHandItem().isEmpty(), "Planting costs one cactus");
        use(helper, player, InteractionHand.OFF_HAND, new ItemStack(Items.OAK_SAPLING));
        helper.assertBlockPresent(Blocks.POTTED_OAK_SAPLING, TARGET);
        helper.assertTrue(player.getOffhandItem().isEmpty(), "The used hand pays for the swap");
        helper.assertItemEntityCountIs(Items.CACTUS, TARGET, 1, 1);
        use(helper, player, InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.assertBlockPresent(Blocks.FLOWER_POT, TARGET);
        helper.assertValueEqual(player.getInventory().countItem(Items.OAK_SAPLING), 1,
                "Empty-hand removal still returns the plant to the inventory");
        helper.assertItemEntityNotPresent(Items.OAK_SAPLING, TARGET, 1);
        helper.succeed();
    }

    @GameTest
    public void creativeSwapHasNoCostOrDrop(GameTestHelper helper) {
        helper.setBlock(TARGET.below(), Blocks.STONE);
        helper.setBlock(TARGET, Blocks.POTTED_CACTUS);
        var plant = new ItemStack(Items.FERN);
        use(helper, player(helper, GameType.CREATIVE), InteractionHand.MAIN_HAND, plant);
        helper.assertBlockPresent(Blocks.POTTED_FERN, TARGET);
        helper.assertValueEqual(plant.getCount(), 1, "Creative plant count");
        helper.assertItemEntityNotPresent(Items.CACTUS, TARGET, 1);
        helper.succeed();
    }

    @GameTest
    public void creativeBoneMealInTheOffhandKeepsItsCount(GameTestHelper helper) {
        helper.setBlock(TARGET.below(), Blocks.WATER);
        helper.setBlock(TARGET, Blocks.LILY_PAD);
        var meal = new ItemStack(Items.BONE_MEAL, 2);
        use(helper, player(helper, GameType.CREATIVE), InteractionHand.OFF_HAND, meal);
        helper.assertValueEqual(meal.getCount(), 2, "Creative bone meal count");
        helper.assertBlockPresent(Blocks.LILY_PAD, TARGET);
        helper.assertItemEntityCountIs(Items.LILY_PAD, TARGET, 1, 1);
        helper.succeed();
    }

    @GameTest
    public void shovelCanMakeAndRestoreAPath(GameTestHelper helper) {
        var player = player(helper, GameType.SURVIVAL);
        var shovel = new ItemStack(Items.IRON_SHOVEL);
        helper.setBlock(TARGET, Blocks.GRASS_BLOCK);
        use(helper, player, InteractionHand.MAIN_HAND, shovel);
        helper.assertBlockPresent(Blocks.DIRT_PATH, TARGET);
        use(helper, player, InteractionHand.MAIN_HAND, shovel);
        helper.assertBlockPresent(Blocks.DIRT_PATH, TARGET);
        helper.assertValueEqual(shovel.getDamageValue(), 1, "Only flattening costs durability");
        player.setShiftKeyDown(true);
        use(helper, player, InteractionHand.MAIN_HAND, shovel);
        helper.assertBlockPresent(Blocks.DIRT, TARGET);
        helper.assertValueEqual(shovel.getDamageValue(), 2, "Restoring costs one more durability");
        helper.succeed();
    }

    @GameTest
    public void occupiedPathStaysPut(GameTestHelper helper) {
        helper.setBlock(TARGET, Blocks.DIRT_PATH);
        var player = player(helper, GameType.SURVIVAL);
        player.setShiftKeyDown(true);
        var shovel = new ItemStack(Items.STONE_SHOVEL);
        // Feet on the path intersect only the top pixel of a full dirt block
        var path = helper.getBlockState(TARGET);
        double height = path.getCollisionShape(helper.getLevel(), helper.absolutePos(TARGET))
                .max(Direction.Axis.Y);
        var feet = Vec3.atBottomCenterOf(TARGET).add(0, height, 0);
        var chicken = helper.spawnWithNoFreeWill(EntityTypes.CHICKEN, feet);
        use(helper, player, InteractionHand.OFF_HAND, shovel);
        helper.assertBlockPresent(Blocks.DIRT_PATH, TARGET);
        helper.assertValueEqual(shovel.getDamageValue(), 0, "Blocked use is free");
        chicken.discard();
        use(helper, player, InteractionHand.OFF_HAND, shovel);
        helper.assertBlockPresent(Blocks.DIRT, TARGET);
        helper.assertValueEqual(shovel.getDamageValue(), 1, "Offhand shovel damage");
        helper.succeed();
    }

    @GameTest
    public void onlyShovelsRestorePathsAndCreativeKeepsDurability(GameTestHelper helper) {
        helper.setBlock(TARGET, Blocks.DIRT_PATH);
        var player = player(helper, GameType.CREATIVE);
        player.setShiftKeyDown(true);
        use(helper, player, InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_AXE));
        helper.assertBlockPresent(Blocks.DIRT_PATH, TARGET);
        var shovel = new ItemStack(Items.DIAMOND_SHOVEL);
        use(helper, player, InteractionHand.MAIN_HAND, shovel);
        helper.assertBlockPresent(Blocks.DIRT, TARGET);
        helper.assertValueEqual(shovel.getDamageValue(), 0, "Creative durability");
        helper.succeed();
    }

    private static ServerPlayer player(GameTestHelper helper, GameType mode) {
        return (ServerPlayer) helper.makeMockServerPlayer(mode);
    }

    // Let Minecraft dispatch block vs item use and apply the game mode's costs
    private static void use(
            GameTestHelper helper, ServerPlayer player, InteractionHand hand, ItemStack stack) {
        player.setItemInHand(hand, stack);
        var pos = helper.absolutePos(TARGET);
        var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        player.gameMode.useItemOn(player, helper.getLevel(), stack, hand, hit);
    }
}
