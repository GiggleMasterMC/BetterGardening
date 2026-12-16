package io.github.gigglemastermc.bettergardening;

import java.util.Set;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.Nullable;

/** Scoped to one bone meal attempt, including sneaking players who want a random bend */
public record AzaleaGrowthContext(
        ServerLevel level, BlockPos origin, @Nullable Direction direction, boolean flowering) {
    private static final ThreadLocal<AzaleaGrowthContext> CURRENT = new ThreadLocal<>();
    private static final int BLOSSOM_ONE_IN = 5;

    public boolean grow(BooleanSupplier action) {
        var previous = CURRENT.get();
        CURRENT.set(this);
        try {
            return action.getAsBoolean();
        } finally {
            // Another mod may have triggered this growth inside a second bone meal action
            CURRENT.set(previous);
        }
    }

    public static @Nullable AzaleaGrowthContext current(LevelAccessor level) {
        // World generation uses a region and never has a player click to look up
        if (!(level instanceof ServerLevel)) {
            return null;
        }
        var current = CURRENT.get();
        return current != null && current.level == level ? current : null;
    }

    public static @Nullable AzaleaGrowthContext at(LevelAccessor level, BlockPos origin) {
        var current = current(level);
        return current != null && current.origin.equals(origin) ? current : null;
    }

    public void tryHangBlossom(Set<BlockPos> logs) {
        // Roll once per tree so a longer bend doesn't increase the odds
        if (!flowering || !logs.contains(origin) || level.getRandom().nextInt(BLOSSOM_ONE_IN) != 0) {
            return;
        }

        var blossom = Blocks.SPORE_BLOSSOM.defaultBlockState();
        BlockPos target = null;
        int furthest = 0;
        for (var log : logs) {
            int reach = Math.abs(log.getX() - origin.getX()) + Math.abs(log.getZ() - origin.getZ());
            if (reach <= furthest || !level.getBlockState(log).is(BlockTags.LOGS)) {
                continue;
            }
            var below = log.below();
            if (level.isEmptyBlock(below) && blossom.canSurvive(level, below)) {
                target = below;
                furthest = reach;
            }
        }
        if (target != null) {
            level.setBlockAndUpdate(target, blossom);
        }
    }
}
