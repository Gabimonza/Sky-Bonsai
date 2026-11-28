package com.skybonsai.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "skybonsai");
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = CREATIVE_MODE_TABS.register("skybonsai_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.skybonsai"))
            .icon(() -> new ItemStack(ModItems.COMMON_ACORN.get()))
            .displayItems((parameters, output) -> {
                output.accept(ModItems.COMMON_ACORN.get());
                output.accept(ModItems.BONSAI_POT.get());
                output.accept(ModItems.HOPPING_BONSAI_POT.get());
                for (var item : ModItems.SAPLINGS.values()) {
                    output.accept(item.get());
                }
                for (var item : ModItems.ACORNS.values()) {
                    output.accept(item.get());
                }
                for (var item : ModItems.ACORNS_ROASTED.values()) {
                    output.accept(item.get());
                }
                for (var item : ModItems.LEAVES.values()) {
                    output.accept(item.get());
                }
                for (var item : ModItems.RESINS.values()) {
                    output.accept(item.get());
                }
            })
            .build());

    private ModCreativeTabs() {
    }

    public static void register(IEventBus bus) {
        CREATIVE_MODE_TABS.register(bus);
    }
}
