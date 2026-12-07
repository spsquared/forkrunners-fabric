package spsquared.forkrunners.world.item.component;

import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import spsquared.forkrunners.ForkRunners;

public final class FRDataComponents {
    private FRDataComponents() {}

    public static void init() {}

    /**
     * Register a persistent data component type. Add a tooltip with
     * {@code ItemComponentTooltipProviderRegistry} if needed.
     *
     * @param name The unique ID string of the component type
     * @param codec Codec for persistence (NBT serialization)
     * @return Holder of the registered data component type, bound once the registry freezes
     */
    private static <T> Holder.Reference<DataComponentType<T>> register(String name, Codec<T> codec) {
        return Registry.registerForHolder(BuiltInRegistries.DATA_COMPONENT_TYPE, ForkRunners.id(name), DataComponentType.<T>builder().persistent(codec).build());
    }
}
