package io.github.gigglemastermc.bettergardening.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.gigglemastermc.bettergardening.AzaleaGrowthContext;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TreeFeature.class)
abstract class TreeFeatureMixin {
    // Vanilla must check the extra height before placing roots or logs
    @ModifyExpressionValue(
            method = "doPlace",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/levelgen/feature/trunkplacers/TrunkPlacer;"
                            + "getTreeHeight(Lnet/minecraft/util/RandomSource;)I"))
    private int betterGardening$height(
            int height,
            @Local(argsOnly = true) WorldGenLevel level,
            @Local(argsOnly = true) BlockPos origin) {
        return AzaleaGrowthContext.at(level, origin) == null ? height : height + 1;
    }

    // Only consider this tree's own logs once the leaves and decorations are in place
    @ModifyReturnValue(method = "updateLeaves", at = @At("TAIL"))
    private static DiscreteVoxelShape betterGardening$blossom(
            DiscreteVoxelShape leaves, LevelAccessor level, BoundingBox bounds, Set<BlockPos> logs) {
        var current = AzaleaGrowthContext.current(level);
        if (current != null) {
            current.tryHangBlossom(logs);
        }
        return leaves;
    }
}
