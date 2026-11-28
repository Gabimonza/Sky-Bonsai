package com.skybonsai.registry;

import com.skybonsai.tree.TreeType;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.FoodProperties.Builder;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.Items;

public class ModItems {
   public static final Items ITEMS = DeferredRegister.createItems("skybonsai");
   public static final DeferredItem<BlockItem> BONSAI_POT = ITEMS.registerSimpleBlockItem(ModBlocks.BONSAI_POT);
   public static final DeferredItem<BlockItem> HOPPING_BONSAI_POT = ITEMS.registerSimpleBlockItem(ModBlocks.HOPPING_BONSAI_POT);
   public static final Map<TreeType, DeferredItem<BlockItem>> SAPLINGS = new EnumMap<>(TreeType.class);
   public static final Map<TreeType, DeferredItem<BlockItem>> LEAVES = new EnumMap<>(TreeType.class);
   public static final Map<TreeType, DeferredItem<BlockItem>> LOGS = new EnumMap<>(TreeType.class);
   public static final Map<TreeType, DeferredItem<BlockItem>> AMBERS = new EnumMap<>(TreeType.class);
   public static final Map<TreeType, DeferredItem<Item>> ACORNS = new EnumMap<>(TreeType.class);
   public static final Map<TreeType, DeferredItem<Item>> ACORNS_ROASTED = new EnumMap<>(TreeType.class);
   public static final Map<TreeType, DeferredItem<Item>> RESINS = new EnumMap<>(TreeType.class);
   public static final DeferredItem<Item> COMMON_ACORN = ITEMS.registerSimpleItem("acorn", () -> new Properties().food(new Builder().nutrition(2).saturationModifier(0.2F).build()));

   public static void register(IEventBus bus) {
      ITEMS.register(bus);
   }

   static {
      FoodProperties rawAcornFood = new Builder().nutrition(2).saturationModifier(0.2F).build();
      FoodProperties roastedAcornFood = new Builder().nutrition(5).saturationModifier(0.6F).build();

      for (TreeType type : TreeType.values()) {
         SAPLINGS.put(type, ITEMS.registerSimpleBlockItem((Holder)ModBlocks.SAPLINGS.get(type)));
         LEAVES.put(type, ITEMS.registerSimpleBlockItem((Holder)ModBlocks.LEAVES.get(type)));
         LOGS.put(type, ITEMS.registerSimpleBlockItem((Holder)ModBlocks.LOGS.get(type)));
         AMBERS.put(type, ITEMS.registerSimpleBlockItem((Holder)ModBlocks.AMBERS.get(type)));
         ACORNS.put(type, ITEMS.registerSimpleItem(type.getId() + "_acorn", () -> new Properties().food(rawAcornFood)));
         ACORNS_ROASTED.put(type, ITEMS.registerSimpleItem(type.getId() + "_acorn_roasted", () -> new Properties().food(roastedAcornFood)));
         RESINS.put(type, ITEMS.registerSimpleItem(type.getId() + "_resin", Properties::new));
      }
   }
}

