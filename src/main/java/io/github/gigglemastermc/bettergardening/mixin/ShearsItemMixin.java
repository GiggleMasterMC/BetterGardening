package io.github.gigglemastermc.bettergardening.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.gigglemastermc.bettergardening.gardening.Pruning;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ShearsItem.class)
abstract class ShearsItemMixin {
    // Let Minecraft crop growing tips and try the item's block transformer first
    @ModifyReturnValue(method = "useOn", at = @At("TAIL"))
    private InteractionResult betterGardening$prune(
            InteractionResult result, UseOnContext context) {
        if (result == InteractionResult.PASS && Pruning.cut(context)) {
            return InteractionResult.SUCCESS_SERVER;
        }
        return result;
    }
}
