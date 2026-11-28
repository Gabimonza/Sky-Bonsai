package com.skybonsai.fluid;

import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class SkyBonsaiCauldronBlock extends LayeredCauldronBlock {
    public SkyBonsaiCauldronBlock(CauldronInteraction.Dispatcher interactions, BlockBehaviour.Properties properties) {
        super(Biome.Precipitation.NONE, interactions, properties);
    }
}
