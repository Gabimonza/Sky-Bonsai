package com.skybonsai.ore;

import com.skybonsai.api.OreSaplingCompat;
import com.skybonsai.api.OreSaplingRegistration;
import net.minecraft.world.level.ItemLike;

public final class OreSaplingRegistry {
    private OreSaplingRegistry() {
    }

    public static OreSaplingRegistration bindSaplingItem(ItemLike item) {
        return OreSaplingCompat.bindSaplingItem(item);
    }
}
