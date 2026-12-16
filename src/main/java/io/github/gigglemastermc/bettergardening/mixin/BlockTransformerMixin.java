package io.github.gigglemastermc.bettergardening.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockTransformer.class)
abstract class BlockTransformerMixin {
    // Let vanilla and data packs handle their own tool actions first
    @ModifyReturnValue(method = "transformBlock", at = @At("RETURN"))
    private InteractionResult betterGardening$restorePath(
            InteractionResult result, UseOnContext context) {
        if (result != InteractionResult.PASS
                || !context.isSecondaryUseActive()
                || !context.getItemInHand().is(ItemTags.SHOVELS)
                || !(context.getLevel() instanceof ServerLevel level)) {
            return result;
        }

        var pos = context.getClickedPos();
        if (!level.getBlockState(pos).is(Blocks.DIRT_PATH)) {
            return result;
        }

        // Dirt is one pixel taller than a path. Include the player holding the shovel
        var dirt = Blocks.DIRT.defaultBlockState();
        if (!level.isUnobstructed(dirt, pos, CollisionContext.empty())
                || !level.setBlockAndUpdate(pos, dirt)) {
            return result;
        }

        var player = context.getPlayer();
        context.getItemInHand().hurtAndBreak(1, player, context.getHand());
        level.playSound(null, pos, dirt.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1, 1);
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        return InteractionResult.SUCCESS_SERVER;
    }
}
