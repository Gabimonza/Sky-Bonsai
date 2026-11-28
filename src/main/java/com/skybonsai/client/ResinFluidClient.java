package com.skybonsai.client;

import com.skybonsai.registry.ModFluidTypes;
import com.skybonsai.registry.ModFluids;
import com.skybonsai.tree.TreeType;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.fluid.FluidTintSources;

@EventBusSubscriber(modid = "skybonsai", value = Dist.CLIENT)
public final class ResinFluidClient {
    private ResinFluidClient() {
    }

    @SubscribeEvent
    public static void registerFluidModels(RegisterFluidModelsEvent event) {
        event.register(new net.minecraft.client.renderer.block.FluidModel.Unbaked(
                new Material(Identifier.fromNamespaceAndPath("minecraft", "block/water_still"), true),
                new Material(Identifier.fromNamespaceAndPath("minecraft", "block/water_flow"), true),
                null,
                FluidTintSources.constant(0xFFF5F5F5)),
                ModFluids.MILK.get(), ModFluids.MILK_FLOWING.get());
        for (TreeType type : TreeType.values()) {
            Material still = new Material(Identifier.fromNamespaceAndPath("skybonsai", "block/still"), true);
            Material flowing = new Material(Identifier.fromNamespaceAndPath("skybonsai", "block/flowing"), true);
            event.register(new net.minecraft.client.renderer.block.FluidModel.Unbaked(still, flowing, null,
                    FluidTintSources.constant(type.getColorRgb() | 0xFF000000)),
                    ModFluids.RESIN.get(type), ModFluids.RESIN_FLOWING.get(type));
        }
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerFluidType(new IClientFluidTypeExtensions() {
        }, ModFluidTypes.MILK_TYPE);
        for (TreeType type : TreeType.values()) {
            event.registerFluidType(new IClientFluidTypeExtensions() {
            }, ModFluidTypes.RESIN_TYPES.get(type));
        }
    }
}
