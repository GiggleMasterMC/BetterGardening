package io.github.gigglemastermc.bettergardening.gardening;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

public final class FlowerPots {
    private FlowerPots() {}

    public static boolean repot(
            ServerLevel level,
            BlockPos pos,
            BlockState current,
            BlockState replacement,
            Player player,
            ItemStack stack) {
        // Only the player who replaced this exact pot gets its old plant
        if (current.is(replacement.getBlock())
                || level.getBlockState(pos) != current
                || !level.setBlockAndUpdate(pos, replacement)) {
            return false;
        }

        if (!player.hasInfiniteMaterials()) {
            var oldPlant = ((FlowerPotBlock) current.getBlock()).getPotted();
            stack.shrink(1);
            Containers.dropItemStack(
                    level, pos.getX(), pos.getY(), pos.getZ(), new ItemStack(oldPlant));
        }
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        player.awardStat(Stats.POT_FLOWER);
        return true;
    }
}
