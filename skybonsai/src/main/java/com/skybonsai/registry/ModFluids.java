package com.skybonsai.registry;

import com.skybonsai.fluid.MilkFlowingFluid;
import com.skybonsai.fluid.MilkSourceFluid;
import com.skybonsai.fluid.ResinFlowingFluid;
import com.skybonsai.fluid.ResinSourceFluid;
import com.skybonsai.fluid.SkyBonsaiCauldronBlock;
import com.skybonsai.tree.TreeType;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FlowingFluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModFluids {
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, "skybonsai");
    public static final DeferredRegister<Block> FLUID_BLOCKS = DeferredRegister.createBlocks("skybonsai");
    public static final DeferredRegister.Items FLUID_ITEMS = DeferredRegister.createItems("skybonsai");
    public static final Map<TreeType, DeferredHolder<Fluid, FlowingFluid>> RESIN = new EnumMap<>(TreeType.class);
    public static final Map<TreeType, DeferredHolder<Fluid, FlowingFluid>> RESIN_FLOWING = new EnumMap<>(TreeType.class);
    public static final Map<TreeType, DeferredHolder<Block, LiquidBlock>> RESIN_BLOCKS = new EnumMap<>(TreeType.class);
    public static final Map<TreeType, DeferredHolder<Item, BucketItem>> RESIN_BUCKETS = new EnumMap<>(TreeType.class);
    public static final DeferredHolder<Fluid, FlowingFluid> MILK = FLUIDS.register("milk", () -> new MilkSourceFluid(milkProperties()));
    public static final DeferredHolder<Fluid, FlowingFluid> MILK_FLOWING = FLUIDS.register("milk_flowing", () -> new MilkFlowingFluid(milkProperties()));
    public static final DeferredHolder<Block, LiquidBlock> MILK_BLOCK = FLUID_BLOCKS.register("milk", () -> new LiquidBlock(MILK.get(), fluidBlockProperties("milk")));
    public static final DeferredHolder<Item, BucketItem> MILK_BUCKET = FLUID_ITEMS.register("milk_bucket", key -> new BucketItem(MILK.get(), new Item.Properties()
            .setId(ResourceKey.create(Registries.ITEM, key))
            .stacksTo(1)
            .craftRemainder(net.minecraft.world.item.Items.BUCKET)));
    public static final DeferredRegister.Blocks CAULDRON_BLOCKS = DeferredRegister.createBlocks("skybonsai");
    public static final CauldronInteraction.Dispatcher MILK_CAULDRON_INTERACTIONS = new CauldronInteraction.Dispatcher();
    public static final DeferredBlock<Block> MILK_CAULDRON = CAULDRON_BLOCKS.register("milk_cauldron", () -> new SkyBonsaiCauldronBlock(
            MILK_CAULDRON_INTERACTIONS, cauldronProperties("milk_cauldron")));
    public static final Map<TreeType, DeferredBlock<Block>> RESIN_CAULDRONS = new EnumMap<>(TreeType.class);
    public static final Map<TreeType, CauldronInteraction.Dispatcher> RESIN_CAULDRON_INTERACTIONS = new EnumMap<>(TreeType.class);

    static {
        for (TreeType type : TreeType.values()) {
            String id = type.getId() + "_resin";
            DeferredHolder<Fluid, FlowingFluid> source = FLUIDS.register(id, () -> new ResinSourceFluid(properties(type)));
            DeferredHolder<Fluid, FlowingFluid> flowing = FLUIDS.register(id + "_flowing", () -> new ResinFlowingFluid(properties(type)));
            RESIN.put(type, source);
            RESIN_FLOWING.put(type, flowing);
            RESIN_BLOCKS.put(type, FLUID_BLOCKS.register(id, () -> new LiquidBlock(source.get(), fluidBlockProperties(id))));
            RESIN_BUCKETS.put(type, FLUID_ITEMS.register(id + "_bucket", key -> new BucketItem(source.get(), new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, key))
                    .stacksTo(1)
                    .craftRemainder(net.minecraft.world.item.Items.BUCKET))));
            CauldronInteraction.Dispatcher interactions = new CauldronInteraction.Dispatcher();
            RESIN_CAULDRON_INTERACTIONS.put(type, interactions);
            RESIN_CAULDRONS.put(type, CAULDRON_BLOCKS.register(id + "_cauldron", () -> new SkyBonsaiCauldronBlock(
                    interactions, cauldronProperties(id + "_cauldron"))));
        }
    }

    private static BlockBehaviour.Properties fluidBlockProperties(String id) {
        return BlockBehaviour.Properties.of()
                .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("skybonsai", id)))
                .noLootTable()
                .liquid()
                .replaceable()
                .noCollision()
                .pushReaction(PushReaction.DESTROY)
                .strength(100.0F)
                .sound(SoundType.EMPTY);
    }

    private static BlockBehaviour.Properties cauldronProperties(String id) {
        return BlockBehaviour.Properties.of()
                .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("skybonsai", id)))
                .strength(2.0F)
                .sound(SoundType.METAL)
                .noOcclusion();
    }

    private static BaseFlowingFluid.Properties properties(TreeType type) {
        String id = type.getId() + "_resin";
        return new BaseFlowingFluid.Properties(
                () -> ModFluidTypes.RESIN_TYPES.get(type).get(),
                () -> RESIN.get(type).get(),
                () -> RESIN_FLOWING.get(type).get())
                .block(() -> RESIN_BLOCKS.get(type).get())
                .bucket(() -> RESIN_BUCKETS.get(type).get())
                .slopeFindDistance(4)
                .levelDecreasePerBlock(2)
                .tickRate(10)
                .explosionResistance(100.0F);
    }

    private static BaseFlowingFluid.Properties milkProperties() {
        return new BaseFlowingFluid.Properties(
                () -> ModFluidTypes.MILK_TYPE.get(),
                () -> MILK.get(),
                () -> MILK_FLOWING.get())
                .block(() -> MILK_BLOCK.get())
                .bucket(() -> MILK_BUCKET.get())
                .slopeFindDistance(4)
                .levelDecreasePerBlock(2)
                .tickRate(10)
                .explosionResistance(100.0F);
    }

    private ModFluids() {
    }

    public static void register(IEventBus bus) {
        FLUIDS.register(bus);
        FLUID_BLOCKS.register(bus);
        FLUID_ITEMS.register(bus);
        CAULDRON_BLOCKS.register(bus);
    }
}
