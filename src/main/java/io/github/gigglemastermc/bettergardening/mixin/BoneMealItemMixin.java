package io.github.gigglemastermc.bettergardening.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.gigglemastermc.bettergardening.gardening.DirectedGrowth;
import io.github.gigglemastermc.bettergardening.gardening.PlantPropagation;
import io.github.gigglemastermc.bettergardening.tree.AzaleaGrowth;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BoneMealItem.class)
abstract class BoneMealItemMixin {
    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    private void betterGardening$growOne(
            UseOnContext context, CallbackInfoReturnable<InteractionResult> callback) {
        if (context.isSecondaryUseActive()) {
            var result = DirectedGrowth.apply(context);
            if (result != InteractionResult.PASS) {
                callback.setReturnValue(result);
            }
        }
    }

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
        var tree = AzaleaGrowth.forClick(context, stack, level, pos);
        if (tree == null) {
            return grow.call(stack, level, pos);
        }
        return tree.grow(() -> grow.call(stack, level, pos));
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
        if (level instanceof ServerLevel server && PlantPropagation.apply(server, pos, state, stack)) {
            callback.setReturnValue(true);
        }
    }
}
