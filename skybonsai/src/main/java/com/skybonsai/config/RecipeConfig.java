package com.skybonsai.config;

import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.ModifyRecipeJsonsEvent;

import java.util.List;
@EventBusSubscriber(modid = "skybonsai")
public final class RecipeConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ENABLE_VANILLA_SAPLINGS;
    public static final ModConfigSpec.BooleanValue ENABLE_ORE_SAPLINGS;
    public static final ModConfigSpec.BooleanValue ENABLE_ACORN_PROCESSING;
    public static final ModConfigSpec.BooleanValue ENABLE_TREE_PROCESSING;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> DISABLED_RECIPES;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.comment("Configuracion de recetas de Sky Bonsai").push("recipes");
        ENABLE_VANILLA_SAPLINGS = builder.comment("Activa las recetas de saplings hechas con acorns y resin")
                .define("enable_vanilla_saplings", true);
        ENABLE_ORE_SAPLINGS = builder.comment("Activa las recetas de saplings hechas directamente con menas")
                .define("enable_ore_saplings", true);
        ENABLE_ACORN_PROCESSING = builder.comment("Activa las recetas de fundicion y ahumado de acorns")
                .define("enable_acorn_processing", true);
        ENABLE_TREE_PROCESSING = builder.comment("Activa las recetas de amber, troncos y planks")
                .define("enable_tree_processing", true);
        DISABLED_RECIPES = builder.comment("IDs individuales desactivados, por ejemplo: [\"skybonsai:iron_sapling\"]")
                .defineListAllowEmpty("disabled_recipes", List.of(), value -> value instanceof String);
        builder.pop();
        SPEC = builder.build();
        ModLoadingContext.get().getActiveContainer().registerConfig(ModConfig.Type.COMMON, SPEC, "skybonsai-recipes.toml");
    }

    private RecipeConfig() {
    }

    @SubscribeEvent
    public static void filterRecipes(ModifyRecipeJsonsEvent event) {
        event.getRecipeJsons().entrySet().removeIf(entry -> isDisabled(entry.getKey()));
    }

    private static boolean isDisabled(Identifier id) {
        if (id == null || !"skybonsai".equals(id.getNamespace())) {
            return false;
        }

        String path = id.getPath();
        List<? extends String> disabledRecipes = DISABLED_RECIPES.get();
        if (disabledRecipes != null && (disabledRecipes.contains(id.toString()) || disabledRecipes.contains(path))) {
            return true;
        }
        if (path.endsWith("_sapling_from_ore")) {
            return !ENABLE_ORE_SAPLINGS.get();
        }
        if (path.endsWith("_sapling")) {
            return !ENABLE_VANILLA_SAPLINGS.get();
        }
        if (path.endsWith("_acorn_smelting") || path.endsWith("_acorn_smoking")) {
            return !ENABLE_ACORN_PROCESSING.get();
        }
        if (path.endsWith("_amber") || path.endsWith("_amber_blasting") || path.endsWith("_amber_smelting") || path.endsWith("_log_to_planks")) {
            return !ENABLE_TREE_PROCESSING.get();
        }
        return false;
    }
}
