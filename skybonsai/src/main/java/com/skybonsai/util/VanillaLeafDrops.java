package com.skybonsai.util;

import com.skybonsai.registry.ModItems;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.bus.api.SubscribeEvent;

public final class VanillaLeafDrops {
    private VanillaLeafDrops() {
    }

    @SubscribeEvent
    public static void addCommonAcorn(BlockDropsEvent event) {
        if (!isVanillaLeaves(event.getState())) {
            return;
        }
        if (event.getLevel().getRandom().nextFloat() < 0.25F) {
            event.getDrops().add(new ItemEntity(
                    event.getLevel(),
                    event.getPos().getX() + 0.5D,
                    event.getPos().getY() + 0.5D,
                    event.getPos().getZ() + 0.5D,
                    ModItems.COMMON_ACORN.get().getDefaultInstance()));
        }
    }

    private static boolean isVanillaLeaves(net.minecraft.world.level.block.state.BlockState state) {
        return state.is(Blocks.OAK_LEAVES)
                || state.is(Blocks.SPRUCE_LEAVES)
                || state.is(Blocks.BIRCH_LEAVES)
                || state.is(Blocks.JUNGLE_LEAVES)
                || state.is(Blocks.ACACIA_LEAVES)
                || state.is(Blocks.CHERRY_LEAVES)
                || state.is(Blocks.DARK_OAK_LEAVES)
                || state.is(Blocks.PALE_OAK_LEAVES)
                || state.is(Blocks.MANGROVE_LEAVES);
    }
}
