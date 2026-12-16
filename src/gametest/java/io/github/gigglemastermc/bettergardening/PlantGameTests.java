package io.github.gigglemastermc.bettergardening;

import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FlowerBedBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class PlantGameTests {
    private static final BlockPos PLANT = new BlockPos(3, 2, 3);

    @GameTest
    public void oneMealDropsOneCopyAndLeavesTheFlowerInPlace(GameTestHelper helper) {
        helper.setBlock(PLANT.below(), Blocks.DIRT);
        for (var flower : List.of(
                Blocks.DANDELION, Blocks.GOLDEN_DANDELION, Blocks.POPPY, Blocks.BLUE_ORCHID,
                Blocks.ALLIUM, Blocks.AZURE_BLUET, Blocks.RED_TULIP, Blocks.ORANGE_TULIP,
                Blocks.WHITE_TULIP, Blocks.PINK_TULIP, Blocks.OXEYE_DAISY, Blocks.CORNFLOWER,
                Blocks.LILY_OF_THE_VALLEY, Blocks.TORCHFLOWER,
                Blocks.OPEN_EYEBLOSSOM, Blocks.CLOSED_EYEBLOSSOM, Blocks.CACTUS_FLOWER)) {
            checkFlower(helper, flower);
        }
        if (FabricLoader.getInstance().isModLoaded("friendsandfoes")) {
            var buttercup = BuiltInRegistries.BLOCK.get(Identifier.parse("friendsandfoes:buttercup"));
            checkFlower(helper, buttercup.orElseThrow().value());
        }

        helper.setBlock(PLANT.below(), Blocks.END_STONE);
        checkFlower(helper, Blocks.CHORUS_FLOWER);
        helper.setBlock(PLANT.above(), Blocks.STONE);
        checkFlower(helper, Blocks.SPORE_BLOSSOM);
        helper.succeed();
    }

    @GameTest
    public void tallFlowersDropOnlyOnce(GameTestHelper helper) {
        var pos = PLANT.north(2);
        for (var flower : List.of(
                Blocks.SUNFLOWER, Blocks.PEONY, Blocks.ROSE_BUSH, Blocks.LILAC, Blocks.PITCHER_PLANT)) {
            helper.setBlock(pos.below(), Blocks.DIRT);
            DoublePlantBlock.placeAt(helper.getLevel(), flower.defaultBlockState(),
                    helper.absolutePos(pos), Block.UPDATE_NONE);
            click(helper, pos.above());
            helper.assertBlockPresent(flower, pos);
            helper.assertBlockPresent(flower, pos.above());
            helper.assertItemEntityCountIs(flower.asItem(), pos.above(), 1, 1);
            click(helper, pos);
            helper.assertItemEntityCountIs(flower.asItem(), pos, 2, 2);
            pos = pos.south();
        }
        helper.succeed();
    }

    @GameTest
    public void petalsFillTheirBlockBeforeDroppingAnItem(GameTestHelper helper) {
        helper.setBlock(PLANT.below(), Blocks.DIRT);
        for (var flower : List.of(Blocks.PINK_PETALS, Blocks.WILDFLOWERS)) {
            helper.setBlock(PLANT, flower);
            for (int amount = 2; amount <= 4; amount++) {
                click(helper, PLANT);
                helper.assertBlockProperty(PLANT, FlowerBedBlock.AMOUNT, amount);
                helper.assertItemEntityNotPresent(flower.asItem(), PLANT, 1);
            }
            click(helper, PLANT);
            helper.assertItemEntityCountIs(flower.asItem(), PLANT, 1, 1);
        }
        helper.succeed();
    }

    @GameTest
    public void dispenserCanFarmFlowers(GameTestHelper helper) {
        helper.setBlock(PLANT.below(), Blocks.DIRT);
        helper.setBlock(PLANT, Blocks.POPPY);
        helper.assertValueEqual(dispense(helper, PLANT), 1, "Dispenser should spend one bone meal");
        helper.assertBlockPresent(Blocks.POPPY, PLANT);
        helper.assertItemEntityCountIs(Items.POPPY, PLANT, 1, 1);
        helper.succeed();
    }

    @GameTest
    public void witherRosesCannotBeCopied(GameTestHelper helper) {
        helper.setBlock(PLANT.below(), Blocks.SOUL_SAND);
        helper.setBlock(PLANT, Blocks.WITHER_ROSE);
        var player = GameTestInteractions.player(helper, GameType.SURVIVAL);
        for (var hand : InteractionHand.values()) {
            for (boolean sneaking : List.of(false, true)) {
                player.setShiftKeyDown(sneaking);
                var meal = new ItemStack(Items.BONE_MEAL, 2);
                GameTestInteractions.use(helper, player, hand, meal, PLANT);
                helper.assertValueEqual(meal.getCount(), 2, "Bone meal left in " + hand);
                helper.assertBlockPresent(Blocks.WITHER_ROSE, PLANT);
                helper.assertItemEntityNotPresent(Items.WITHER_ROSE);
                player.setItemInHand(hand, ItemStack.EMPTY);
            }
        }
        helper.assertValueEqual(dispense(helper, PLANT), 2, "Bone meal left in the dispenser");
        helper.assertBlockPresent(Blocks.WITHER_ROSE, PLANT);
        helper.assertItemEntityNotPresent(Items.WITHER_ROSE);

        helper.setBlock(PLANT, Blocks.POTTED_WITHER_ROSE);
        helper.assertValueEqual(useBoneMeal(helper, PLANT), 2, "Potted rose");
        helper.assertValueEqual(dispense(helper, PLANT), 2, "Dispenser facing a potted rose");
        helper.assertBlockPresent(Blocks.POTTED_WITHER_ROSE, PLANT);
        helper.assertItemEntityNotPresent(Items.WITHER_ROSE);
        helper.succeed();
    }

    @GameTest
    public void dispensersCannotTurnStoneIntoMoss(GameTestHelper helper) {
        helper.setBlock(PLANT, Blocks.STONE);
        helper.setBlock(PLANT.east(), Blocks.MOSS_BLOCK);
        helper.assertValueEqual(dispense(helper, PLANT), 2, "Unused bone meal");
        helper.assertBlockPresent(Blocks.STONE, PLANT);
        helper.succeed();
    }

    @GameTest
    public void lilyPadStaysOnItsWaterSource(GameTestHelper helper) {
        helper.setBlock(PLANT.below(), Blocks.WATER);
        helper.setBlock(PLANT, Blocks.LILY_PAD);
        checkCopies(helper, PLANT, Items.LILY_PAD, 0);
        helper.assertBlockState(PLANT.below(), Blocks.WATER.defaultBlockState());
        helper.succeed();
    }

    @GameTest
    public void hangingRootsKeepTheirSupportAndWater(GameTestHelper helper) {
        helper.setBlock(PLANT.above(), Blocks.ROOTED_DIRT);
        helper.setBlock(PLANT, Blocks.HANGING_ROOTS);
        checkCopies(helper, PLANT, Items.HANGING_ROOTS, 0);
        helper.setBlock(PLANT, Blocks.HANGING_ROOTS.defaultBlockState()
                .setValue(BlockStateProperties.WATERLOGGED, true));
        checkCopies(helper, PLANT, Items.HANGING_ROOTS, 2);
        helper.assertBlockPresent(Blocks.ROOTED_DIRT, PLANT.above());
        helper.succeed();
    }

    @GameTest
    public void fernGrowsBeforeEitherHalfCanDropSmallFerns(GameTestHelper helper) {
        helper.setBlock(PLANT.below(), Blocks.DIRT);
        helper.setBlock(PLANT, Blocks.FERN);
        click(helper, PLANT);
        helper.assertItemEntityNotPresent(Items.FERN, PLANT, 2);
        helper.assertBlockPresent(Blocks.LARGE_FERN, PLANT);
        helper.assertBlockPresent(Blocks.LARGE_FERN, PLANT.above());
        var lower = helper.getBlockState(PLANT);
        var upper = helper.getBlockState(PLANT.above());
        checkCopies(helper, PLANT, Items.FERN, 0);
        checkCopies(helper, PLANT.above(), Items.FERN, 2);
        helper.assertBlockState(PLANT, lower);
        helper.assertBlockState(PLANT.above(), upper);
        helper.assertItemEntityNotPresent(Items.LARGE_FERN, PLANT, 2);
        helper.succeed();
    }

    @GameTest
    public void blockedFernAndMissedPadCostNothing(GameTestHelper helper) {
        helper.setBlock(PLANT.below(), Blocks.WATER);
        helper.assertValueEqual(dispense(helper, PLANT), 2, "Dispenser aimed above water");
        helper.assertBlockState(PLANT.below(), Blocks.WATER.defaultBlockState());
        helper.assertItemEntityNotPresent(Items.LILY_PAD, PLANT, 1);
        helper.setBlock(PLANT.below(), Blocks.DIRT);
        helper.setBlock(PLANT, Blocks.FERN);
        helper.setBlock(PLANT.above(), Blocks.STONE);
        helper.assertValueEqual(useBoneMeal(helper, PLANT), 2, "Blocked fern, player");
        helper.assertValueEqual(dispense(helper, PLANT), 2, "Blocked fern, dispenser");
        helper.assertItemEntityNotPresent(Items.FERN, PLANT, 1);
        helper.assertBlockPresent(Blocks.FERN, PLANT);
        helper.assertBlockPresent(Blocks.STONE, PLANT.above());
        helper.succeed();
    }

    @GameTest
    public void wheatStillGrowsAndStopsAtMaturity(GameTestHelper helper) {
        helper.setBlock(PLANT.below(), Blocks.FARMLAND);
        var ripe = Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, CropBlock.MAX_AGE);
        helper.setBlock(PLANT, ripe.setValue(CropBlock.AGE, CropBlock.MAX_AGE - 1));
        click(helper, PLANT);
        helper.assertBlockState(PLANT, ripe);
        helper.assertValueEqual(useBoneMeal(helper, PLANT), 2, "Ripe wheat, player");
        helper.assertValueEqual(dispense(helper, PLANT), 2, "Ripe wheat, dispenser");
        helper.assertBlockState(PLANT, ripe);
        helper.assertItemEntityNotPresent(Items.WHEAT, PLANT, 1);
        helper.assertItemEntityNotPresent(Items.WHEAT_SEEDS, PLANT, 1);
        helper.succeed();
    }

    @GameTest
    public void dispensersLeavePatchesAndTallGrassAlone(GameTestHelper helper) {
        helper.setBlock(PLANT.below(), Blocks.DIRT);
        var patch = Blocks.WILDFLOWERS.defaultBlockState().setValue(FlowerBedBlock.AMOUNT, 3);
        helper.setBlock(PLANT, patch);
        var shears = new ItemStack(Items.SHEARS);
        helper.assertValueEqual(dispense(helper, PLANT, shears), 1, "Shears stay in the dispenser");
        helper.assertBlockState(PLANT, patch);
        DoublePlantBlock.placeAt(helper.getLevel(), Blocks.TALL_GRASS.defaultBlockState(),
                helper.absolutePos(PLANT), Block.UPDATE_NONE);
        helper.assertValueEqual(dispense(helper, PLANT, shears), 1, "Dispenser kept its shears");
        helper.assertBlockPresent(Blocks.TALL_GRASS, PLANT);
        helper.assertBlockPresent(Blocks.TALL_GRASS, PLANT.above());
        helper.assertValueEqual(shears.getDamageValue(), 0, "Unused shears");
        helper.succeed();
    }

    @GameTest
    public void dispensersCannotRepotOrRestorePaths(GameTestHelper helper) {
        helper.setBlock(PLANT.below(), Blocks.STONE);
        helper.setBlock(PLANT, Blocks.POTTED_CACTUS);
        dispense(helper, PLANT, new ItemStack(Items.POPPY));
        helper.assertBlockPresent(Blocks.POTTED_CACTUS, PLANT);
        helper.assertItemEntityCountIs(Items.POPPY, PLANT, 1, 1);
        helper.assertItemEntityNotPresent(Items.CACTUS, PLANT, 1);

        helper.setBlock(PLANT, Blocks.DIRT_PATH);
        dispense(helper, PLANT, new ItemStack(Items.IRON_SHOVEL));
        helper.assertBlockPresent(Blocks.DIRT_PATH, PLANT);
        helper.assertItemEntityCountIs(Items.IRON_SHOVEL, PLANT, 1, 1);
        helper.succeed();
    }

    private static void checkCopies(GameTestHelper helper, BlockPos pos, Item drop, int previous) {
        var original = helper.getBlockState(pos);
        click(helper, pos);
        helper.assertBlockState(pos, original);
        helper.assertItemEntityCountIs(drop, pos, 2, previous + 1);
        helper.assertValueEqual(dispense(helper, pos), 1, "Dispenser bone meal left");
        helper.assertBlockState(pos, original);
        helper.assertItemEntityCountIs(drop, pos, 2, previous + 2);
    }

    private static int dispense(GameTestHelper helper, BlockPos target) {
        return dispense(helper, target, new ItemStack(Items.BONE_MEAL, 2));
    }

    // Tick the dispenser itself so the game selects the behavior and updates the slot
    private static int dispense(GameTestHelper helper, BlockPos target, ItemStack stack) {
        var source = helper.absolutePos(target).north();
        var level = helper.getLevel();
        var state = Blocks.DISPENSER.defaultBlockState()
                .setValue(DispenserBlock.FACING, Direction.SOUTH);
        level.setBlockAndUpdate(source, state);
        var entity = (DispenserBlockEntity) level.getBlockEntity(source);
        entity.setItem(0, stack);
        state.tick(level, source, level.getRandom());
        return entity.getItem(0).getCount();
    }

    @GameTest
    public void leavesAndFlowerPotsAreNotFlowers(GameTestHelper helper) {
        helper.setBlock(PLANT.below(), Blocks.STONE);
        for (var block : List.of(
                Blocks.CHERRY_LEAVES, Blocks.FLOWERING_AZALEA_LEAVES, Blocks.POTTED_POPPY)) {
            helper.setBlock(PLANT, block);
            var meal = new ItemStack(Items.BONE_MEAL);
            helper.assertFalse(BoneMealItem.growCrop(meal, helper.getLevel(), helper.absolutePos(PLANT)),
                    "Unexpected growth on " + block);
            helper.assertValueEqual(meal.getCount(), 1, "Invalid use should keep the bone meal");
        }
        helper.succeed();
    }

    private static void checkFlower(GameTestHelper helper, Block flower) {
        helper.setBlock(PLANT, flower);
        var before = helper.getBlockState(PLANT);
        click(helper, PLANT);
        helper.assertBlockState(PLANT, before);
        helper.assertItemEntityCountIs(flower.asItem(), PLANT, 1, 1);
    }

    private static void click(GameTestHelper helper, BlockPos target) {
        helper.assertValueEqual(
                useBoneMeal(helper, target), 1, "Bone meal left after using it on " + helper.getBlockState(target));
    }

    private static int useBoneMeal(GameTestHelper helper, BlockPos target) {
        var click = GameTestInteractions.boneMeal(helper, helper.absolutePos(target), 2);
        var meal = click.getItemInHand();
        meal.useOn(click);
        return meal.getCount();
    }
}
