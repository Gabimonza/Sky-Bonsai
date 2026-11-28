package com.skybonsai.tree;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.function.Supplier;

public enum TreeType {
    IRON("iron", "Iron", "Hierro", () -> Items.RAW_IRON, () -> Items.IRON_INGOT, 188, 153, 128),
    GOLD("gold", "Gold", "Oro", () -> Items.RAW_GOLD, () -> Items.GOLD_INGOT, 252, 238, 75),
    LAPIS("lapis", "Lapis", "Lapislázuli", () -> Items.LAPIS_LAZULI, () -> Items.LAPIS_LAZULI, 28, 87, 198),
    REDSTONE("redstone", "Redstone", "Redstone", () -> Items.REDSTONE, () -> Items.REDSTONE, 151, 3, 3),
    DIAMOND("diamond", "Diamond", "Diamante", () -> Items.DIAMOND, () -> Items.DIAMOND, 119, 206, 251),
    COAL("coal", "Coal", "Carbón", () -> Items.COAL, () -> Items.COAL, 45, 45, 45),
    COPPER("copper", "Copper", "Cobre", () -> Items.RAW_COPPER, () -> Items.COPPER_INGOT, 208, 103, 72),
    EMERALD("emerald", "Emerald", "Esmeralda", () -> Items.EMERALD, () -> Items.EMERALD, 23, 221, 98),
    NETHERITE("netherite", "Netherite", "Inframundita", () -> Items.NETHERITE_SCRAP, () -> Items.NETHERITE_INGOT, 76, 65, 67),
    QUARTZ("quartz", "Quartz", "Cuarzo", () -> Items.QUARTZ, () -> Items.QUARTZ, 235, 230, 220),
    GLOWSTONE("glowstone", "Glowstone", "Piedra luminosa", () -> Items.GLOWSTONE_DUST, () -> Items.GLOWSTONE_DUST, 255, 196, 64),
    OBSIDIAN("obsidian", "Obsidian", "Obsidiana", () -> Items.OBSIDIAN, () -> Items.OBSIDIAN, 35, 25, 50),
    NETHERRACK("netherrack", "Netherrack", "Netherrack", () -> Items.NETHERRACK, () -> Items.NETHERRACK, 125, 55, 45);

    private final String id;
    private final String englishName;
    private final String spanishName;
    private final Supplier<Item> rawDrop;
    private final Supplier<Item> refinedDrop;
    private final int r;
    private final int g;
    private final int b;

    TreeType(String id, String englishName, String spanishName, Supplier<Item> rawDrop, Supplier<Item> refinedDrop, int r, int g, int b) {
        this.id = id;
        this.englishName = englishName;
        this.spanishName = spanishName;
        this.rawDrop = rawDrop;
        this.refinedDrop = refinedDrop;
        this.r = r;
        this.g = g;
        this.b = b;
    }

    public String getId() {
        return id;
    }

    public String getEnglishName() {
        return englishName;
    }

    public String getSpanishName() {
        return spanishName;
    }

    public Item getRawDrop() {
        return rawDrop.get();
    }

    public Item getRefinedDrop() {
        return refinedDrop.get();
    }

    public int getRed() {
        return r;
    }

    public int getGreen() {
        return g;
    }

    public int getBlue() {
        return b;
    }

    public int getColorRgb() {
        return r << 16 | g << 8 | b;
    }
}
