package io.github.gigglemastermc.bettergardening.gardening;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.shapes.CollisionContext;

public final class DirectedGrowth {
    private static final Direction[] FACES = Direction.values();
    private static final int BONE_MEAL_PARTICLES = 15;

    private DirectedGrowth() {}

    // Sneaking reserves a matching click even if it fails. Falling through would fertilize the area
    public static InteractionResult apply(UseOnContext context) {
        var player = context.getPlayer();
        var meal = context.getItemInHand();
        if (player == null || !meal.is(Items.BONE_MEAL)
                || !(context.getLevel() instanceof ServerLevel level)) {
            return InteractionResult.PASS;
        }

        var pos = context.getClickedPos();
        var ground = level.getBlockState(pos);
        BlockState growth;
        if (context.getHand() == InteractionHand.MAIN_HAND) {
            if (!ground.is(Blocks.GRASS_BLOCK)) {
                return InteractionResult.PASS;
            }
            pos = pos.above();
            var sample = player.getOffhandItem();
            growth = sample.isEmpty()
                    ? Blocks.SHORT_GRASS.defaultBlockState()
                    : PlantPropagation.smallFlower(sample);
            if (growth == null || !level.isEmptyBlock(pos) || !growth.canSurvive(level, pos)) {
                return InteractionResult.FAIL;
            }
        } else {
            // Moss and cave vines are also replaceable, but already have a bone meal action
            if (!player.getMainHandItem().isEmpty() || !ground.is(BlockTags.MOSS_REPLACEABLE)
                    || ground.is(BlockTags.MOSS_BLOCKS) || ground.is(BlockTags.CAVE_VINES)
                    || ground.hasBlockEntity()) {
                return InteractionResult.PASS;
            }
            growth = Blocks.MOSS_BLOCK.defaultBlockState();
            if (!touchesMoss(level, pos)
                    || !level.isUnobstructed(growth, pos, CollisionContext.empty())) {
                return InteractionResult.FAIL;
            }
        }

        if (!level.mayInteract(player, pos) || !level.setBlockAndUpdate(pos, growth)) {
            return InteractionResult.FAIL;
        }
        meal.consume(1, player);
        meal.causeUseVibration(player, GameEvent.ITEM_INTERACT_FINISH);
        level.levelEvent(LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH, pos, BONE_MEAL_PARTICLES);
        return InteractionResult.SUCCESS_SERVER;
    }

    private static boolean touchesMoss(ServerLevel level, BlockPos pos) {
        var neighbor = new BlockPos.MutableBlockPos();
        for (var face : FACES) {
            neighbor.setWithOffset(pos, face);
            if (level.isLoaded(neighbor) && level.getBlockState(neighbor).is(Blocks.MOSS_BLOCK)) {
                return true;
            }
        }
        return false;
    }
}
