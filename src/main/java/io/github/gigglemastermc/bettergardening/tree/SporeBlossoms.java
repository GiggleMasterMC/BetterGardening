package io.github.gigglemastermc.bettergardening.tree;

import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.Nullable;

public final class SporeBlossoms {
    private static final int BLOSSOM_ONE_IN = 5;

    private SporeBlossoms() {}

    public static void tryHang(@Nullable AzaleaGrowth tree, Set<BlockPos> logs) {
        if (tree == null || !tree.flowering() || !logs.contains(tree.origin())) {
            return;
        }
        var level = tree.level();
        // Roll once per tree so a longer bend doesn't increase the odds
        if (level.getRandom().nextInt(BLOSSOM_ONE_IN) != 0) {
            return;
        }

        var origin = tree.origin();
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
