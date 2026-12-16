package io.github.gigglemastermc.bettergardening.gardening;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class PlantPropagation {
    private PlantPropagation() {}

    public static boolean apply(ServerLevel level, BlockPos pos, BlockState state, ItemStack stack) {
        // A plant with its own bone meal behavior keeps the entire attempt, even if it fails
        if (state.getBlock() instanceof BonemealableBlock || !stack.is(Items.BONE_MEAL)) {
            return false;
        }

        var copy = copyOf(state);
        if (copy == Items.AIR) {
            return false;
        }
        Block.popResource(level, pos, new ItemStack(copy));
        stack.shrink(1);
        return true;
    }

    private static Item copyOf(BlockState state) {
        if (state.is(Blocks.LARGE_FERN)) {
            return Items.FERN;
        }
        if (state.is(Blocks.LILY_PAD) || state.is(Blocks.HANGING_ROOTS)) {
            return state.getBlock().asItem();
        }

        // The flowers tag also covers leaves and saplings that attract bees
        if (!state.is(BlockTags.FLOWERS)
                || state.is(Blocks.WITHER_ROSE)
                || state.is(BlockTags.LEAVES)
                || state.is(BlockTags.SAPLINGS)
                || state.is(BlockTags.CROPS)
                || state.hasBlockEntity()) {
            return Items.AIR;
        }
        return state.getBlock().asItem();
    }
}
