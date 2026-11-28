package com.skybonsai.twerk;

import com.skybonsai.block.entity.BonsaiPotBlockEntity;
import com.skybonsai.compat.BonsaiTreesCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TreeGrowingSimulator {
    private static final Map<UUID, Boolean> PREV_SNEAK = new HashMap<>();

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        boolean sneaking = player.isShiftKeyDown();
        boolean wasSneaking = PREV_SNEAK.getOrDefault(player.getUUID(), false);
        PREV_SNEAK.put(player.getUUID(), sneaking);

        if (!sneaking || wasSneaking) {
            return;
        }

        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }

        BlockPos origin = player.blockPosition();
        BlockPos min = origin.offset(-4, -2, -4);
        BlockPos max = origin.offset(4, 2, 4);

        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            boolean boosted;
            if (blockEntity instanceof BonsaiPotBlockEntity pot) {
                if (!pot.hasSapling() || pot.isMature()) {
                    continue;
                }
                pot.boostGrowth(20);
                boosted = true;
            } else {
                boosted = BonsaiTreesCompat.tryBoost(blockEntity);
            }
            if (!boosted) {
                continue;
            }

            level.sendParticles(
                    ParticleTypes.HAPPY_VILLAGER,
                    pos.getX() + 0.5D,
                    pos.getY() + 0.6D,
                    pos.getZ() + 0.5D,
                    3,
                    0.2D,
                    0.1D,
                    0.2D,
                    0.02D
            );
        }
    }
}
