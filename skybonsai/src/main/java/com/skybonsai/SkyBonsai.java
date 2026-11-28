package com.skybonsai;

import com.skybonsai.client.BonsaiPotRenderer;
import com.skybonsai.registry.ModBlockEntities;
import com.skybonsai.registry.ModBlocks;
import com.skybonsai.registry.ModCreativeTabs;
import com.skybonsai.registry.ModItems;
import com.skybonsai.registry.ModFluidTypes;
import com.skybonsai.registry.ModFluids;
import com.skybonsai.fluid.ResinCauldronInteractions;
import com.skybonsai.util.VanillaLeafDrops;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.RegisterCauldronInteractionEvent;
import net.neoforged.neoforge.transfer.fluid.DispenseFluidContainer;
import net.minecraft.world.level.block.DispenserBlock;
import com.skybonsai.twerk.TreeGrowingSimulator;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers;
import net.neoforged.neoforge.common.NeoForge;

@Mod("skybonsai")
public class SkyBonsai {
   public static final String MODID = "skybonsai";

   public SkyBonsai(IEventBus modEventBus) {
      ModBlocks.register(modEventBus);
      ModItems.register(modEventBus);
      ModFluidTypes.register(modEventBus);
      ModFluids.register(modEventBus);
      ModBlockEntities.register(modEventBus);
      ModCreativeTabs.register(modEventBus);
      modEventBus.addListener((RegisterCauldronInteractionEvent.Dispatcher event) -> ResinCauldronInteractions.registerDispatcher(event));
      modEventBus.addListener((RegisterCauldronInteractionEvent.Interaction event) -> ResinCauldronInteractions.registerInteractions(event));
      modEventBus.addListener((net.neoforged.neoforge.fluids.RegisterCauldronFluidContentEvent event) -> ResinCauldronInteractions.registerFluidContent(event));
      modEventBus.addListener(this::commonSetup);
      if (FMLEnvironment.getDist() == Dist.CLIENT) {
         modEventBus.addListener(this::registerRenderers);
      }

      NeoForge.EVENT_BUS.register(TreeGrowingSimulator.class);
      NeoForge.EVENT_BUS.register(VanillaLeafDrops.class);
   }

   private void commonSetup(FMLCommonSetupEvent event) {
      event.enqueueWork(() -> ModFluids.RESIN_BUCKETS.values().forEach(bucket -> DispenserBlock.registerBehavior(bucket.get(), DispenseFluidContainer.getInstance())));
   }

   private void registerRenderers(RegisterRenderers event) {
      event.registerBlockEntityRenderer((BlockEntityType)ModBlockEntities.BONSAI_POT.get(), BonsaiPotRenderer::new);
   }
}
