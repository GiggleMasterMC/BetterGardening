package io.github.gigglemastermc.bettergardening.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.gigglemastermc.bettergardening.gardening.FlowerPots;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FlowerPotBlock.class)
abstract class FlowerPotBlockMixin {
    // Vanilla reaches CONSUME only for a valid new plant and an already occupied pot
    @ModifyExpressionValue(
            method = "useItemOn",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/InteractionResult;CONSUME:"
                            + "Lnet/minecraft/world/InteractionResult$Success;"))
    private InteractionResult.Success betterGardening$repot(
            InteractionResult.Success unchanged,
            ItemStack stack,
            BlockState current,
            Level level,
            BlockPos pos,
            Player player,
            @Local(ordinal = 1) BlockState replacement) {
        if (level instanceof ServerLevel server
                && FlowerPots.repot(server, pos, current, replacement, player, stack)) {
            return InteractionResult.SUCCESS_SERVER;
        }
        return unchanged;
    }
}
