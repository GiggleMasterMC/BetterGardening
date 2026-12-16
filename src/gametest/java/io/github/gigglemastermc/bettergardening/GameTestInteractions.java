package io.github.gigglemastermc.bettergardening;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

final class GameTestInteractions {
    private GameTestInteractions() {}

    static ServerPlayer player(GameTestHelper helper, GameType mode) {
        return (ServerPlayer) helper.makeMockServerPlayer(mode);
    }

    // Let Minecraft dispatch block vs item use and apply the game mode's costs
    static InteractionResult use(
            GameTestHelper helper, ServerPlayer player, InteractionHand hand, ItemStack stack,
            BlockPos target) {
        var hit = prepareBlockUse(player, hand, stack, helper.absolutePos(target));
        return player.gameMode.useItemOn(player, helper.getLevel(), stack, hand, hit);
    }

    static UseOnContext boneMeal(GameTestHelper helper, BlockPos absolutePos, int count) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var hand = InteractionHand.MAIN_HAND;
        var stack = new ItemStack(Items.BONE_MEAL, count);
        return new UseOnContext(player, hand, prepareBlockUse(player, hand, stack, absolutePos));
    }

    static BlockHitResult prepareBlockUse(
            Player player, InteractionHand hand, ItemStack stack, BlockPos absolutePos) {
        player.setItemInHand(hand, stack);
        return new BlockHitResult(Vec3.atCenterOf(absolutePos), Direction.UP, absolutePos, false);
    }
}
