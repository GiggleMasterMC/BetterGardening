package io.github.gigglemastermc.bettergardening.gardening;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FlowerBedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.gameevent.GameEvent;

public final class Pruning {
    private Pruning() {}

    public static boolean cut(UseOnContext context) {
        var player = context.getPlayer();
        var shears = context.getItemInHand();
        if (player == null || !shears.is(Items.SHEARS)
                || !(context.getLevel() instanceof ServerLevel level)) {
            return false;
        }

        var clicked = context.getClickedPos();
        var plant = level.getBlockState(clicked);
        var target = clicked;
        BlockState trimmed;
        if (plant.is(Blocks.PINK_PETALS) || plant.is(Blocks.WILDFLOWERS)) {
            int amount = plant.getValue(FlowerBedBlock.AMOUNT);
            if (amount == 1) {
                return false;
            }
            trimmed = plant.setValue(FlowerBedBlock.AMOUNT, amount - 1);
        } else if (plant.is(Blocks.TALL_GRASS) || plant.is(Blocks.LARGE_FERN)) {
            var half = plant.getValue(DoublePlantBlock.HALF);
            var otherPos = clicked.relative(half.getDirectionToOther());
            var other = level.getBlockState(otherPos);
            if (!other.is(plant.getBlock())
                    || other.getValue(DoublePlantBlock.HALF) != half.getOtherHalf()
                    || !level.mayInteract(player, otherPos)) {
                return false;
            }

            // Vanilla clears the top when the base changes. Only an intact pair can drop loot
            target = half == DoubleBlockHalf.UPPER ? otherPos : clicked;
            trimmed = (plant.is(Blocks.TALL_GRASS) ? Blocks.SHORT_GRASS : Blocks.FERN)
                    .defaultBlockState();
            if (!trimmed.canSurvive(level, target)) {
                return false;
            }
        } else {
            return false;
        }

        if (!level.mayInteract(player, clicked) || !level.setBlockAndUpdate(target, trimmed)) {
            return false;
        }
        level.playSound(null, target, SoundEvents.GROWING_PLANT_CROP, SoundSource.BLOCKS, 1, 1);
        level.gameEvent(GameEvent.BLOCK_CHANGE, target, GameEvent.Context.of(player, trimmed));
        shears.hurtAndBreak(1, player, context.getHand());
        return true;
    }
}
