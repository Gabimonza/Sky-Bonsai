package com.skybonsai.ore;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class OreSaplingData {
    public static final String ORE_ID = "ore_id";
    public static final String COLOR = "color";
    private static final int DEFAULT_COLOR = 0x808080;

    private OreSaplingData() {
    }

    public static ItemStack create(ItemStack ore, ItemStack sapling) {
        return create(ore, sapling, DEFAULT_COLOR);
    }

    public static ItemStack create(ItemStack ore, ItemStack sapling, int color) {
        if (ore == null || ore.isEmpty() || sapling == null || sapling.isEmpty()) {
            return ItemStack.EMPTY;
        }
        Identifier oreId = oreIdentifier(ore);
        if (oreId == null) {
            return ItemStack.EMPTY;
        }
        ItemStack result = sapling.copyWithCount(1);
        CompoundTag tag = new CompoundTag();
        tag.putString(ORE_ID, oreId.toString());
        tag.putInt(COLOR, color == 0 ? DEFAULT_COLOR : color);
        result.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return result;
    }

    public static String getOreId(ItemStack stack) {
        Identifier identifier = getOreIdentifier(stack);
        return identifier == null ? "" : identifier.toString();
    }

    public static Identifier getOreIdentifier(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return null;
        }
        String value = data.copyTag().getStringOr(ORE_ID, "");
        return value.isEmpty() ? null : Identifier.tryParse(value);
    }

    public static int getColor(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return DEFAULT_COLOR;
        }
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? DEFAULT_COLOR : data.copyTag().getIntOr(COLOR, DEFAULT_COLOR);
    }

    private static Identifier oreIdentifier(ItemStack stack) {
        try {
            return stack.getItem().builtInRegistryHolder().key().identifier();
        } catch (RuntimeException ignored) {
            return null;
        }
    }
}
