package com.skybonsai.registry;

import com.skybonsai.block.BonsaiPotBlock;
import com.skybonsai.block.OreAmberBlock;
import com.skybonsai.block.OreLeavesBlock;
import com.skybonsai.block.OreLogBlock;
import com.skybonsai.block.OreSaplingBlock;
import com.skybonsai.tree.TreeType;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.Blocks;

public class ModBlocks {
   public static final Blocks BLOCKS = DeferredRegister.createBlocks("skybonsai");
   public static final DeferredBlock<BonsaiPotBlock> BONSAI_POT = BLOCKS.register(
      "bonsai_pot", () -> new BonsaiPotBlock(false, createProperties("bonsai_pot").strength(1.5F).sound(SoundType.STONE).noOcclusion())
   );
   public static final DeferredBlock<BonsaiPotBlock> HOPPING_BONSAI_POT = BLOCKS.register(
      "hopping_bonsai_pot", () -> new BonsaiPotBlock(true, createProperties("hopping_bonsai_pot").strength(2.0F).sound(SoundType.STONE).noOcclusion())
   );
   public static final Map<TreeType, DeferredBlock<OreSaplingBlock>> SAPLINGS = new EnumMap<>(TreeType.class);
   public static final Map<TreeType, DeferredBlock<OreLeavesBlock>> LEAVES = new EnumMap<>(TreeType.class);
   public static final Map<TreeType, DeferredBlock<OreLogBlock>> LOGS = new EnumMap<>(TreeType.class);
   public static final Map<TreeType, DeferredBlock<OreAmberBlock>> AMBERS = new EnumMap<>(TreeType.class);

   private static Properties createProperties(String name) {
      return Properties.of().setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("skybonsai", name)));
   }

   public static void register(IEventBus bus) {
      BLOCKS.register(bus);
   }

   static {
      for (TreeType type : TreeType.values()) {
         String saplingName = type.getId() + "_sapling";
         SAPLINGS.put(
            type,
            BLOCKS.register(saplingName, () -> new OreSaplingBlock(type, createProperties(saplingName).noCollision().instabreak().sound(SoundType.GRASS)))
         );
         String leavesName = type.getId() + "_leaves";
         LEAVES.put(
            type,
            BLOCKS.register(
               leavesName,
               () -> new OreLeavesBlock(
                  type,
                  createProperties(leavesName)
                     .strength(0.2F)
                     .sound(SoundType.GRASS)
                     .noOcclusion()
                     .isValidSpawn((state, getter, pos, entityType) -> false)
                     .isSuffocating((state, getter, pos) -> false)
                     .isViewBlocking((state, getter, pos) -> false)
               )
            )
         );
         String logName = type.getId() + "_log";
         LOGS.put(type, BLOCKS.register(logName, () -> new OreLogBlock(type, createProperties(logName).strength(2.0F).sound(SoundType.WOOD))));
         String amberName = type.getId() + "_amber";
         AMBERS.put(
            type,
            BLOCKS.register(amberName, () -> new OreAmberBlock(type, createProperties(amberName).strength(1.5F, 3.0F).sound(SoundType.AMETHYST).noOcclusion()))
         );
      }
   }
}
