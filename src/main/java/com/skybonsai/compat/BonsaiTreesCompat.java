package com.skybonsai.compat;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.fml.ModList;

import java.lang.reflect.Method;

public final class BonsaiTreesCompat {
    private static final String MOD_ID = "bonsaitrees";
    private static final String POT_CLASS = "org.dave.bonsaitrees.tile.TileBonsaiPot";

    private BonsaiTreesCompat() {
    }

    public static boolean tryBoost(BlockEntity blockEntity) {
        if (!ModList.get().isLoaded(MOD_ID)) {
            return false;
        }

        try {
            Class<?> potType = Class.forName(POT_CLASS, false, BonsaiTreesCompat.class.getClassLoader());
            if (!potType.isInstance(blockEntity)) {
                return false;
            }

            Method hasSapling = potType.getMethod("hasSapling");
            Method isGrowing = potType.getMethod("isGrowing");
            Method boostProgress = potType.getMethod("boostProgress");
            if (!Boolean.TRUE.equals(hasSapling.invoke(blockEntity)) || !Boolean.TRUE.equals(isGrowing.invoke(blockEntity))) {
                return false;
            }

            boostProgress.invoke(blockEntity);
            return true;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return false;
        }
    }
}
