package io.github.gigglemastermc.bettergardening;

import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;

/** Scoped to one bone meal attempt, including sneaking players who want a random bend */
public record AzaleaGrowthContext(
        ServerLevel level, BlockPos origin, Optional<Direction> direction, boolean flowering) {
    public static final ScopedValue<AzaleaGrowthContext> CURRENT = ScopedValue.newInstance();
    private static final int BLOSSOM_ONE_IN = 5;

    public static boolean appliesTo(WorldGenLevel level, BlockPos origin) {
        return CURRENT.isBound() && CURRENT.get().level == level && CURRENT.get().origin.equals(origin);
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
