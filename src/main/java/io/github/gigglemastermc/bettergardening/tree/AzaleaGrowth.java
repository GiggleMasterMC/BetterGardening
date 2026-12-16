package io.github.gigglemastermc.bettergardening.tree;

import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.Nullable;

/** One player growth attempt. A null direction leaves the bend to Minecraft */
public record AzaleaGrowth(
        ServerLevel level, BlockPos origin, @Nullable Direction direction, boolean flowering) {
    private static final ThreadLocal<AzaleaGrowth> CURRENT = new ThreadLocal<>();

    public static @Nullable AzaleaGrowth forClick(
            UseOnContext click, ItemStack stack, Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel server) || click.getPlayer() == null
                || !stack.is(Items.BONE_MEAL)) {
            return null;
        }
        var state = level.getBlockState(pos);
        boolean flowering = state.is(Blocks.FLOWERING_AZALEA);
        if (!flowering && !state.is(Blocks.AZALEA)) {
            return null;
        }
        var direction = click.isSecondaryUseActive() ? null : click.getHorizontalDirection();
        return new AzaleaGrowth(server, pos.immutable(), direction, flowering);
    }

    public boolean grow(BooleanSupplier action) {
        var previous = CURRENT.get();
        CURRENT.set(this);
        try {
            return action.getAsBoolean();
        } finally {
            // Restore an outer click if a mod triggered another growth attempt inside it
            CURRENT.set(previous);
        }
    }

    public static @Nullable AzaleaGrowth current(LevelAccessor level) {
        // World generation uses a region and never has a player click to look up
        if (!(level instanceof ServerLevel)) {
            return null;
        }
        var current = CURRENT.get();
        return current != null && current.level == level ? current : null;
    }

    public static @Nullable AzaleaGrowth at(LevelAccessor level, BlockPos origin) {
        var current = current(level);
        return current != null && current.origin.equals(origin) ? current : null;
    }

    // Raise the trunk and the start of the canopy together
    public static int extraHeight(LevelAccessor level, BlockPos origin) {
        return at(level, origin) == null ? 0 : 1;
    }

    public static Direction bend(LevelAccessor level, BlockPos origin, Direction random) {
        var tree = at(level, origin);
        return tree == null || tree.direction == null ? random : tree.direction;
    }
}
