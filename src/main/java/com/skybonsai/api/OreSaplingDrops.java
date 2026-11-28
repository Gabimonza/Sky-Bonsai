package com.skybonsai.api;

import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

import java.util.List;

@FunctionalInterface
public interface OreSaplingDrops {
    List<ItemStack> create(ItemStack sapling, RandomSource random);
}
