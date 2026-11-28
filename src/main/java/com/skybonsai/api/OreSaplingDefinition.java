package com.skybonsai.api;

import net.minecraft.resources.Identifier;
import net.minecraft.world.level.ItemLike;

public record OreSaplingDefinition(Identifier oreId, ItemLike ingredient, int color, OreSaplingDrops drops) {
}
