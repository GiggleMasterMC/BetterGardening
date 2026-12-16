package io.github.gigglemastermc.bettergardening.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.gigglemastermc.bettergardening.gardening.DirtPaths;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockTransformer.class)
abstract class BlockTransformerMixin {
    // Let vanilla and data packs handle their own tool actions first
    @ModifyReturnValue(method = "transformBlock", at = @At("RETURN"))
    private InteractionResult betterGardening$restorePath(
            InteractionResult result, UseOnContext context) {
        if (result == InteractionResult.PASS && DirtPaths.restore(context)) {
            return InteractionResult.SUCCESS_SERVER;
        }
        return result;
    }
}
