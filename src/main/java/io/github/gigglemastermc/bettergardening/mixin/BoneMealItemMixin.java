package io.github.gigglemastermc.bettergardening.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.gigglemastermc.bettergardening.AzaleaGrowthContext;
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
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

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
                        context.isSecondaryUseActive() ? null : context.getHorizontalDirection(),
                        flowering);
                return bend.grow(() -> grow.call(stack, level, pos));
            }
        }
        return grow.call(stack, level, pos);
    }

    // Players and dispensers both pass through here with the target state already loaded
    @Inject(
            method = "growCrop",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;getBlock()"
                            + "Lnet/minecraft/world/level/block/Block;"),
            cancellable = true)
    private static void betterGardening$propagate(
            ItemStack stack,
            Level level,
            BlockPos pos,
            CallbackInfoReturnable<Boolean> callback,
            @Local BlockState state) {
        // Leave the entire attempt to a plant with its own bone meal behavior, even if it fails
        if (state.getBlock() instanceof BonemealableBlock
                || !(level instanceof ServerLevel)
                || !stack.is(Items.BONE_MEAL)) {
            return;
        }

        var copy = betterGardening$copyOf(state);
        if (copy != Items.AIR) {
            Block.popResource(level, pos, new ItemStack(copy));
            stack.shrink(1);
            callback.setReturnValue(true);
        }
    }

    private static Item betterGardening$copyOf(BlockState state) {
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
