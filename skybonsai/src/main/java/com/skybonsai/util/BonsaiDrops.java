package com.skybonsai.util;

import com.skybonsai.block.OreSaplingBlock;
import com.skybonsai.registry.ModItems;
import com.skybonsai.tree.TreeType;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class BonsaiDrops {
    private BonsaiDrops() {
    }

    public static List<ItemStack> getDrops(ItemStack sapling, RandomSource random) {
        List<ItemStack> drops = new ArrayList<>();
        if (sapling.isEmpty()) {
            return drops;
        }

        if (sapling.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof OreSaplingBlock oreSapling) {
            TreeType type = oreSapling.getTreeType();
            if (random.nextFloat() < 0.5F) {
                drops.add(new ItemStack(ModItems.ACORNS.get(type).get(), 1 + random.nextInt(8)));
            }
            if (random.nextFloat() < 0.5F) {
                drops.add(new ItemStack(ModItems.RESINS.get(type).get(), 1 + random.nextInt(8)));
            }
            if (random.nextFloat() < 0.7F) {
                drops.add(new ItemStack(ModItems.LEAVES.get(type).get(), 1 + random.nextInt(6)));
            }
            if (random.nextFloat() < 0.9F) {
                drops.add(new ItemStack(ModItems.LOGS.get(type).get(), 4 + random.nextInt(6)));
            }
            if (random.nextFloat() < 0.1F) {
                drops.add(new ItemStack(ModItems.SAPLINGS.get(type).get()));
            }
            if (random.nextFloat() < 0.5F) {
                drops.add(new ItemStack(Items.STICK, 3 + random.nextInt(10)));
            }
            if (random.nextFloat() < 0.15F) {
                drops.add(new ItemStack(type.getRawDrop(), 1 + random.nextInt(3)));
            }
            return drops;
        }

        String path = BuiltInRegistries.ITEM.getKey(sapling.getItem()).getPath();
        if (path.contains("oak") && !path.contains("dark")) {
            addVanillaDrops(drops, random, Items.OAK_LOG, Items.OAK_LEAVES, sapling, Items.APPLE);
        } else if (path.contains("dark_oak")) {
            addVanillaDrops(drops, random, Items.DARK_OAK_LOG, Items.DARK_OAK_LEAVES, sapling, Items.APPLE);
        } else if (path.contains("birch")) {
            addVanillaDrops(drops, random, Items.BIRCH_LOG, Items.BIRCH_LEAVES, sapling, null);
        } else if (path.contains("spruce")) {
            addVanillaDrops(drops, random, Items.SPRUCE_LOG, Items.SPRUCE_LEAVES, sapling, null);
        } else if (path.contains("jungle")) {
            addVanillaDrops(drops, random, Items.JUNGLE_LOG, Items.JUNGLE_LEAVES, sapling, Items.COCOA_BEANS);
        } else if (path.contains("acacia")) {
            addVanillaDrops(drops, random, Items.ACACIA_LOG, Items.ACACIA_LEAVES, sapling, null);
        } else if (path.contains("cherry")) {
            addVanillaDrops(drops, random, Items.CHERRY_LOG, Items.CHERRY_LEAVES, sapling, null);
        } else if (path.contains("mangrove")) {
            addVanillaDrops(drops, random, Items.MANGROVE_LOG, Items.MANGROVE_LEAVES, sapling, null);
        } else if (path.contains("pale_oak")) {
            addVanillaDrops(drops, random, Items.OAK_LOG, Items.PALE_OAK_LEAVES, sapling, null);
        } else {
            if (random.nextFloat() < 0.75F) {
                drops.add(new ItemStack(Items.STICK, 1 + random.nextInt(3)));
            }
            if (random.nextFloat() < 0.25F) {
                drops.add(sapling.copyWithCount(1));
            }
        }
        return drops;
    }

    private static void addVanillaDrops(List<ItemStack> drops, RandomSource random, ItemLike log, ItemLike leaves, ItemStack sapling, ItemLike special) {
        if (random.nextFloat() < 0.75F) {
            drops.add(new ItemStack(log, 5 + random.nextInt(8)));
        }
        if (random.nextFloat() < 0.6F) {
            drops.add(new ItemStack(Items.STICK, 3 + random.nextInt(10)));
        }
        if (random.nextFloat() < 0.5F) {
            drops.add(new ItemStack(leaves, 1 + random.nextInt(6)));
        }
        if (random.nextFloat() < 0.25F) {
            drops.add(new ItemStack(ModItems.COMMON_ACORN.get()));
        }
        if (random.nextFloat() < 0.25F) {
            drops.add(sapling.copyWithCount(1));
        }
        if (special != null && random.nextFloat() < 0.15F) {
            drops.add(new ItemStack(special, 1 + random.nextInt(3)));
        }
    }
}
