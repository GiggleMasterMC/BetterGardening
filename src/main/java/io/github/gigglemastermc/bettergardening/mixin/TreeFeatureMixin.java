package io.github.gigglemastermc.bettergardening.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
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
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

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
        return AzaleaGrowthContext.appliesTo(level, origin) ? height + 1 : height;
    }

    // Only consider this tree's own logs once the leaves and decorations are in place
    @Inject(method = "updateLeaves", at = @At("TAIL"))
    private static void betterGardening$blossom(
            LevelAccessor level,
            BoundingBox bounds,
            Set<BlockPos> logs,
            Set<BlockPos> decorations,
            Set<BlockPos> roots,
            CallbackInfoReturnable<DiscreteVoxelShape> callback) {
        if (AzaleaGrowthContext.CURRENT.isBound() && AzaleaGrowthContext.CURRENT.get().level() == level) {
            AzaleaGrowthContext.CURRENT.get().tryHangBlossom(logs);
        }
    }
}
