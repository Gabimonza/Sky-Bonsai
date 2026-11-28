package com.skybonsai.compat;

import com.skybonsai.block.BonsaiPotBlock;
import com.skybonsai.block.entity.BonsaiPotBlockEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.ITooltip;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.Element;
import snownee.jade.api.ui.JadeUI;

@WailaPlugin
public final class JadeCompat implements IWailaPlugin {
    private static final IBlockComponentProvider PROVIDER = new BonsaiPotProvider();

    @Override
    public void register(IWailaCommonRegistration registration) {
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(PROVIDER, BonsaiPotBlock.class);
    }

    private static final class BonsaiPotProvider implements IBlockComponentProvider {
        @Override
        public Identifier getUid() {
            return Identifier.fromNamespaceAndPath("skybonsai", "bonsai_pot");
        }

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            if (!(accessor.getBlockEntity() instanceof BonsaiPotBlockEntity pot)) {
                return;
            }

            ItemStack sapling = safeStack(pot.getSapling());
            ItemStack soil = safeStack(pot.getSoil());
            if (!sapling.isEmpty()) {
                tooltip.add(Component.translatable("tooltip.skybonsai.sapling"));
                tooltip.add(JadeUI.item(sapling));
            }
            if (!soil.isEmpty()) {
                tooltip.add(Component.translatable("tooltip.skybonsai.soil"));
                tooltip.add(JadeUI.item(soil));
            }
            if (!sapling.isEmpty() && pot.getGrowthRatio() < 1.0F) {
                int seconds = Math.max(0, (int) Math.ceil((1.0F - pot.getGrowthRatio()) * 30.0F));
                tooltip.add(Component.translatable("tooltip.skybonsai.growth_time", seconds));
            }
        }

        @Override
        public Element getIcon(BlockAccessor accessor, IPluginConfig config, Element currentIcon) {
            if (accessor.getBlockEntity() instanceof BonsaiPotBlockEntity pot) {
                ItemStack sapling = safeStack(pot.getSapling());
                if (!sapling.isEmpty()) {
                    return JadeUI.item(sapling);
                }
            }
            return currentIcon;
        }

        private static ItemStack safeStack(ItemStack stack) {
            return stack == null ? ItemStack.EMPTY : stack;
        }
    }
}
