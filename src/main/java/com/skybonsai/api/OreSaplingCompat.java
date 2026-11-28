package com.skybonsai.api;

import com.skybonsai.ore.OreSaplingData;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class OreSaplingCompat {
    public static final int DEFAULT_COLOR = 0x808080;
    private static final ConcurrentMap<Identifier, OreSaplingDefinition> DEFINITIONS = new ConcurrentHashMap<>();
    private static volatile ItemLike saplingItem;

    private OreSaplingCompat() {
    }

    public static OreSaplingRegistration bindSaplingItem(ItemLike item) {
        if (item == null) {
            return OreSaplingRegistration.failure("sapling item is null");
        }
        saplingItem = item;
        return OreSaplingRegistration.success(null);
    }

    public static OreSaplingRegistration register(Identifier oreId, ItemLike ingredient, int color, OreSaplingDrops drops) {
        if (oreId == null) {
            return OreSaplingRegistration.failure("ore id is null");
        }
        if (ingredient == null) {
            return OreSaplingRegistration.failure("ingredient is null for " + oreId);
        }
        if (drops == null) {
            return OreSaplingRegistration.failure("drop provider is null for " + oreId);
        }

        OreSaplingDefinition definition = new OreSaplingDefinition(oreId, ingredient, color == 0 ? DEFAULT_COLOR : color, drops);
        if (DEFINITIONS.putIfAbsent(oreId, definition) != null) {
            return OreSaplingRegistration.failure("ore id is already registered: " + oreId);
        }
        return OreSaplingRegistration.success(definition);
    }

    public static OreSaplingRegistration register(Identifier oreId, ItemLike ingredient, ItemLike rawDrop, ItemLike refinedDrop, int color) {
        if (rawDrop == null && refinedDrop == null) {
            return OreSaplingRegistration.failure("both drop references are null for " + oreId);
        }
        return register(oreId, ingredient, color, (sapling, random) -> {
            List<ItemStack> drops = new ArrayList<>();
            if (rawDrop != null) {
                drops.add(new ItemStack(rawDrop, 1));
            }
            if (refinedDrop != null) {
                drops.add(new ItemStack(refinedDrop, 1));
            }
            return drops;
        });
    }

    public static OreSaplingRegistration unregister(Identifier oreId) {
        if (oreId == null) {
            return OreSaplingRegistration.failure("ore id is null");
        }
        OreSaplingDefinition removed = DEFINITIONS.remove(oreId);
        return removed == null
                ? OreSaplingRegistration.failure("ore id is not registered: " + oreId)
                : OreSaplingRegistration.success(removed);
    }

    public static Optional<OreSaplingDefinition> find(Identifier oreId) {
        return oreId == null ? Optional.empty() : Optional.ofNullable(DEFINITIONS.get(oreId));
    }

    public static Optional<OreSaplingDefinition> find(ItemStack ingredient) {
        Identifier itemId = itemId(ingredient);
        if (itemId == null) {
            return Optional.empty();
        }
        return find(itemId);
    }

    public static Optional<ItemStack> createSapling(ItemStack ingredient) {
        if (ingredient == null || ingredient.isEmpty() || saplingItem == null) {
            return Optional.empty();
        }
        Optional<OreSaplingDefinition> definition = find(ingredient);
        if (definition.isEmpty()) {
            return Optional.empty();
        }
        ItemStack result = OreSaplingData.create(ingredient, new ItemStack(saplingItem), definition.get().color());
        return result.isEmpty() ? Optional.empty() : Optional.of(result);
    }

    public static List<ItemStack> createDrops(ItemStack sapling, RandomSource random) {
        if (sapling == null || sapling.isEmpty() || random == null) {
            return List.of();
        }
        Identifier oreId = OreSaplingData.getOreIdentifier(sapling);
        OreSaplingDefinition definition = oreId == null ? null : DEFINITIONS.get(oreId);
        if (definition == null) {
            return List.of();
        }
        try {
            List<ItemStack> drops = definition.drops().create(sapling, random);
            return drops == null ? List.of() : Collections.unmodifiableList(new ArrayList<>(drops));
        } catch (RuntimeException ignored) {
            return List.of();
        }
    }

    public static int getColor(ItemStack sapling) {
        return OreSaplingData.getColor(sapling);
    }

    private static Identifier itemId(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        try {
            return BuiltInRegistries.ITEM.getKey(stack.getItem());
        } catch (RuntimeException ignored) {
            return null;
        }
    }
}
