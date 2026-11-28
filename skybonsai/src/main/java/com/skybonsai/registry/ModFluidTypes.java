package com.skybonsai.registry;

import com.skybonsai.tree.TreeType;
import java.util.EnumMap;
import java.util.Map;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModFluidTypes {
    public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, "skybonsai");
    public static final DeferredHolder<FluidType, FluidType> MILK_TYPE = FLUID_TYPES.register("milk", () -> new FluidType(FluidType.Properties.create()
            .descriptionId("fluid_type.skybonsai.milk")
            .density(1030)
            .viscosity(2000)
            .temperature(295)
            .canSwim(false)
            .canDrown(false)
            .isWaterLike(false)));
    public static final Map<TreeType, DeferredHolder<FluidType, FluidType>> RESIN_TYPES = new EnumMap<>(TreeType.class);

    static {
        for (TreeType type : TreeType.values()) {
            RESIN_TYPES.put(type, FLUID_TYPES.register(type.getId() + "_resin", () -> new FluidType(FluidType.Properties.create()
                    .descriptionId("fluid_type.skybonsai." + type.getId() + "_resin")
                    .density(1200)
                    .viscosity(1800)
                    .temperature(350)
                    .canSwim(false)
                    .canDrown(false)
                    .isWaterLike(false))));
        }
    }

    private ModFluidTypes() {
    }

    public static void register(IEventBus bus) {
        FLUID_TYPES.register(bus);
    }
}
