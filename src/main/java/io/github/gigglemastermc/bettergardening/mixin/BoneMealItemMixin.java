package io.github.gigglemastermc.bettergardening.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.gigglemastermc.bettergardening.AzaleaGrowthContext;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BoneMealItem.class)
abstract class BoneMealItemMixin {
    @WrapOperation(
            method = "useOn",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/BoneMealItem;growCrop("
                            + "Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;"
                            + "Lnet/minecraft/core/BlockPos;)Z"))
    private boolean betterGardening$grow(
            ItemStack stack,
            Level level,
            BlockPos pos,
            Operation<Boolean> grow,
            @Local(argsOnly = true) UseOnContext context) {
        if (level instanceof ServerLevel server && context.getPlayer() != null && stack.is(Items.BONE_MEAL)) {
            var state = level.getBlockState(pos);
            boolean flowering = state.is(Blocks.FLOWERING_AZALEA);
            if (flowering || state.is(Blocks.AZALEA)) {
                var bend = new AzaleaGrowthContext(
                        server,
                        pos.immutable(),
                        context.isSecondaryUseActive()
                                ? Optional.empty()
                                : Optional.of(context.getHorizontalDirection()),
                        flowering);
                // A failed attempt must not steer the next tree
                return ScopedValue.where(AzaleaGrowthContext.CURRENT, bend)
                        .call(() -> grow.call(stack, level, pos));
            }
        }
        return grow.call(stack, level, pos);
    }

    // Players and dispensers share this fallback after vanilla declines the bone meal
    @ModifyReturnValue(method = "growCrop", at = @At("RETURN"))
    private static boolean betterGardening$propagate(
            boolean handled, ItemStack stack, Level level, BlockPos pos) {
        if (handled || !(level instanceof ServerLevel) || !stack.is(Items.BONE_MEAL)) {
            return handled;
        }

        var copy = betterGardening$copyOf(level.getBlockState(pos));
        if (copy == Items.AIR) {
            return false;
        }
        Block.popResource(level, pos, new ItemStack(copy));
        stack.shrink(1);
        return true;
    }

    private static Item betterGardening$copyOf(BlockState state) {
        // A blocked fern or failed growth roll must never turn into a copy
        if (state.getBlock() instanceof BonemealableBlock) {
            return Items.AIR;
        }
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
