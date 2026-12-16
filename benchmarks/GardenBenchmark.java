package io.github.gigglemastermc.bettergardening.benchmark;

import com.sun.management.ThreadMXBean;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import java.util.function.IntSupplier;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunctionLoader;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class GardenBenchmark {
    private static final ThreadMXBean MEMORY = ManagementFactory.getPlatformMXBean(ThreadMXBean.class);
    private static final int SAMPLES = 15;
    private static final BlockPos TARGET = new BlockPos(3, 2, 3);
    private static final int CLICKS = 40_000;
    // Changing blocks and spawning items need shorter batches than rejected clicks
    private static final int CHANGES = 128;
    private static final Runnable NO_CLEANUP = () -> {};
    private static volatile int sink;

    // Vanilla runs the same test function from a data pack, without loading Fabric
    public static void main(String[] args) throws Exception {
        var plot = Path.of("packs/garden/data/garden/structure/plot.nbt");
        Files.createDirectories(plot.getParent());
        NbtIo.writeCompressed(NbtUtils.snbtToStructure(Files.readString(Path.of(args[0]))), plot);
        TestFunctionLoader.registerLoader(registry -> registry.accept(
                ResourceKey.create(Registries.TEST_FUNCTION, Identifier.parse("garden:measure")),
                helper -> run(helper, false)));
        net.minecraft.gametest.Main.main(new String[] {
                "--universe", "vanilla-world", "--packs", "packs", "--tests", "garden:measure"
        });
    }

    @GameTest(structure = "bettergardening_test:plot")
    public void measure(GameTestHelper helper) {
        run(helper, FabricLoader.getInstance().isModLoaded("bettergardening"));
    }

    private static void run(GameTestHelper helper, boolean loaded) {
        helper.assertTrue(loaded == Boolean.getBoolean("garden.loaded"), "Unexpected mod list");
        helper.assertTrue(MEMORY.isThreadAllocatedMemoryEnabled(), "Allocation tracking is off");
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var pos = helper.absolutePos(TARGET);
        var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        var meal = new ItemStack(Items.BONE_MEAL, 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, meal);
        var click = new UseOnContext(player, InteractionHand.MAIN_HAND, hit);
        IntSupplier crop = () -> BoneMealItem.growCrop(meal, level, pos) ? 1 : 0;
        IntSupplier use = () -> Items.BONE_MEAL.useOn(click).consumesAction() ? 1 : 0;

        rejectedBoneMeal(helper, crop, use);
        helper.assertValueEqual(meal.getCount(), 2, "Bone meal consumed on a rejected click");
        unchangedBlocks(helper, player, hit);
        player.setItemInHand(InteractionHand.MAIN_HAND, meal);
        azaleas(helper, meal, use);
        plantDrops(helper, meal, crop, loaded);
        if (loaded) {
            gardenChanges(helper, hit);
        }
        helper.succeed();
    }

    private static void rejectedBoneMeal(GameTestHelper helper, IntSupplier crop, IntSupplier use) {
        helper.setBlock(TARGET.below(), Blocks.FARMLAND);
        var ripe = Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, CropBlock.MAX_AGE);
        helper.setBlock(TARGET, ripe);
        measure("wheat_crop", CLICKS, crop, NO_CLEANUP, 0);
        measure("wheat_click", CLICKS, use, NO_CLEANUP, 0);
        helper.setBlock(TARGET, Blocks.STONE);
        measure("stone_crop", CLICKS, crop, NO_CLEANUP, 0);
        measure("stone_click", CLICKS, use, NO_CLEANUP, 0);
    }

    private static void unchangedBlocks(GameTestHelper helper, Player player, BlockHitResult hit) {
        var hand = InteractionHand.MAIN_HAND;
        player.setItemInHand(hand, new ItemStack(Items.STONE_SHOVEL));
        var shovel = new UseOnContext(player, hand, hit);
        IntSupplier dig = () -> Items.STONE_SHOVEL.useOn(shovel).consumesAction() ? 1 : 0;
        measure("shovel", CLICKS, dig, NO_CLEANUP, 0);
        player.setShiftKeyDown(true);
        measure("sneak_shovel", CLICKS, dig, NO_CLEANUP, 0);
        player.setShiftKeyDown(false);

        helper.setBlock(TARGET.below(), Blocks.STONE);
        helper.setBlock(TARGET, Blocks.POTTED_POPPY);
        var poppy = new ItemStack(Items.POPPY);
        player.setItemInHand(hand, poppy);
        var level = helper.getLevel();
        var pot = level.getBlockState(hit.getBlockPos());
        measure("same_pot", CLICKS,
                () -> pot.useItemOn(poppy, level, player, hand, hit).consumesAction() ? 1 : 0,
                NO_CLEANUP, CLICKS);
        helper.assertBlockPresent(Blocks.POTTED_POPPY, TARGET);
        helper.assertValueEqual(poppy.getCount(), 1, "Identical plant consumed");
    }

    private static void azaleas(GameTestHelper helper, ItemStack meal, IntSupplier use) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(TARGET);
        helper.setBlock(TARGET, Blocks.AIR);
        helper.setBlock(TARGET.below(), Blocks.DIRT);
        helper.setBlock(TARGET.above(), Blocks.STONE);
        helper.setBlock(TARGET, Blocks.AZALEA);
        level.getRandom().setSeed(123456);
        measure("blocked_azalea", CHANGES, () -> {
            meal.setCount(2);
            return use.getAsInt();
        }, NO_CLEANUP, CHANGES);
        helper.assertBlockPresent(Blocks.AZALEA, TARGET);

        // A failed roll isolates the cost before tree generation starts
        var azalea = (BonemealableBlock) Blocks.AZALEA;
        level.getRandom().setSeed(1);
        helper.assertFalse(azalea.isBonemealSuccess(level, level.getRandom(), pos,
                level.getBlockState(pos), BonemealSource.INTERACTION), "Seed now grows a tree");
        measure("azalea_roll", CLICKS, () -> {
            level.getRandom().setSeed(1);
            meal.setCount(2);
            return use.getAsInt();
        }, NO_CLEANUP, CLICKS);
        helper.assertBlockPresent(Blocks.STONE, TARGET.above());
    }

    private static void plantDrops(
            GameTestHelper helper, ItemStack meal, IntSupplier crop, boolean loaded) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(TARGET);
        helper.setBlock(TARGET.above(), Blocks.AIR);
        helper.setBlock(TARGET, Blocks.AIR);
        Runnable clear = () -> helper.killAllEntitiesOfClass(ItemEntity.class);
        IntSupplier drop = () -> {
            meal.setCount(2);
            return crop.getAsInt();
        };
        DoublePlantBlock.placeAt(level, Blocks.ROSE_BUSH.defaultBlockState(), pos, Block.UPDATE_NONE);
        measure("rose_bush", CHANGES, drop, clear, CHANGES);
        helper.assertBlockPresent(Blocks.ROSE_BUSH, TARGET);

        // A large fern drops an item only with Better Gardening installed
        if (loaded) {
            helper.setBlock(TARGET, Blocks.AIR);
            helper.setBlock(TARGET.above(), Blocks.AIR);
            helper.setBlock(TARGET, Blocks.FERN);
            helper.assertValueEqual(drop.getAsInt(), 1, "Fern growth");
            helper.assertBlockPresent(Blocks.LARGE_FERN, TARGET.above());
            measure("large_fern", CHANGES, drop, clear, CHANGES);
            helper.assertBlockPresent(Blocks.LARGE_FERN, TARGET);
        }
    }

    private static void gardenChanges(GameTestHelper helper, BlockHitResult hit) {
        var level = helper.getLevel();
        var pos = hit.getBlockPos();
        var player = helper.makeMockServerPlayer(GameType.CREATIVE);
        var hand = InteractionHand.MAIN_HAND;
        var cactus = new ItemStack(Items.CACTUS);
        var poppy = new ItemStack(Items.POPPY);
        helper.setBlock(TARGET.above(), Blocks.AIR);
        helper.setBlock(TARGET, Blocks.AIR);
        helper.setBlock(TARGET.below(), Blocks.STONE);
        helper.setBlock(TARGET, Blocks.POTTED_POPPY);
        measure("creative_pot", CHANGES, () -> {
            var pot = level.getBlockState(pos);
            var plant = pot.is(Blocks.POTTED_POPPY) ? cactus : poppy;
            player.setItemInHand(hand, plant);
            var result = pot.useItemOn(plant, level, player, hand, hit);
            return result.consumesAction() && level.getBlockState(pos) != pot ? 1 : 0;
        }, NO_CLEANUP, CHANGES);
        helper.assertBlockPresent(Blocks.POTTED_POPPY, TARGET);

        // Time a round trip so every operation starts on a path without a synthetic reset
        helper.setBlock(TARGET, Blocks.DIRT_PATH);
        player.setItemInHand(hand, new ItemStack(Items.STONE_SHOVEL));
        player.setShiftKeyDown(true);
        var shovel = new UseOnContext(player, hand, hit);
        measure("path_pair", CHANGES, () -> {
            Items.STONE_SHOVEL.useOn(shovel);
            boolean restored = level.getBlockState(pos).is(Blocks.DIRT);
            Items.STONE_SHOVEL.useOn(shovel);
            return restored && level.getBlockState(pos).is(Blocks.DIRT_PATH) ? 1 : 0;
        }, NO_CLEANUP, CHANGES);
    }

    private static void measure(String name, int count, IntSupplier action, Runnable clear, int expected) {
        var time = new long[SAMPLES];
        var bytes = new long[SAMPLES];
        int warmup = count == CHANGES ? 260 : 20;
        for (int batch = -warmup; batch < SAMPLES; batch++) {
            int sum = 0;
            long allocated = MEMORY.getCurrentThreadAllocatedBytes();
            long start = System.nanoTime();
            for (int i = 0; i < count; i++) {
                sum += action.getAsInt();
            }
            long elapsed = System.nanoTime() - start;
            long used = MEMORY.getCurrentThreadAllocatedBytes() - allocated;
            sink = sum;
            if (sum != expected) {
                throw new AssertionError(name + " handled " + sum + " actions, expected " + expected);
            }
            if (batch >= 0) {
                time[batch] = elapsed;
                bytes[batch] = used;
            }
            clear.run();
        }
        Arrays.sort(time);
        Arrays.sort(bytes);
        System.out.printf(Locale.ROOT, "GARDEN %s %.1f %.1f%n",
                name, (double) time[SAMPLES / 2] / count, (double) bytes[SAMPLES / 2] / count);
    }
}
