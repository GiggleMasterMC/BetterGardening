package io.github.gigglemastermc.bettergardening.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.gigglemastermc.bettergardening.AzaleaGrowthContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.trunkplacers.BendingTrunkPlacer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BendingTrunkPlacer.class)
abstract class BendingTrunkPlacerMixin {
    // Let Vanilla draw a direction so the rest of the tree uses the same random sequence
    @ModifyExpressionValue(
            method = "placeTrunk",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/core/Direction$Plane;getRandomDirection("
                            + "Lnet/minecraft/util/RandomSource;)Lnet/minecraft/core/Direction;"))
    private Direction betterGardening$direction(
            Direction random,
            @Local(argsOnly = true) WorldGenLevel level,
            @Local(argsOnly = true) BlockPos origin) {
        return AzaleaGrowthContext.appliesTo(level, origin)
                ? AzaleaGrowthContext.CURRENT.get().direction().orElse(random)
                : random;
    }

    // Keep the extra block below the canopy instead of adding another layer of foliage
    @ModifyExpressionValue(
            method = "placeTrunk",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/level/levelgen/feature/trunkplacers/BendingTrunkPlacer;"
                            + "minHeightForLeaves:I"))
    private int betterGardening$raiseCanopy(
            int start,
            @Local(argsOnly = true) WorldGenLevel level,
            @Local(argsOnly = true) BlockPos origin) {
        return AzaleaGrowthContext.appliesTo(level, origin) ? start + 1 : start;
    }
}
