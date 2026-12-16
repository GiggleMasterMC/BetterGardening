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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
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

    // Players and dispensers share growCrop. A failed growth attempt must not turn into a free drop
    @ModifyReturnValue(method = "growCrop", at = @At("RETURN"))
    private static boolean betterGardening$duplicateFlower(
            boolean handled, ItemStack stack, Level level, BlockPos pos) {
        if (handled || !(level instanceof ServerLevel) || !stack.is(Items.BONE_MEAL)) {
            return handled;
        }

        // The flowers tag also covers leaves and saplings that attract bees
        var state = level.getBlockState(pos);
        if (!state.is(BlockTags.FLOWERS)
                || state.is(Blocks.WITHER_ROSE)
                || state.getBlock() instanceof BonemealableBlock
                || state.is(BlockTags.LEAVES)
                || state.is(BlockTags.SAPLINGS)
                || state.is(BlockTags.CROPS)
                || state.hasBlockEntity()) {
            return false;
        }
        var flower = state.getBlock().asItem();
        if (flower == Items.AIR) {
            return false;
        }
        Block.popResource(level, pos, new ItemStack(flower));
        stack.shrink(1);
        return true;
    }
}
