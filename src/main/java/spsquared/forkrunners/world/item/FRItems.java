package spsquared.forkrunners.world.item;

import java.util.function.BiFunction;
import java.util.function.Function;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import spsquared.forkrunners.ForkRunners;

public final class FRItems {
    private FRItems() {}

    public static void init() {}

    /**
     * Register an item. Optionally add the item to creative tabs
     *
     * @param name The unique ID string of the item
     * @param factory Item instance factory
     * @param tabs Creative tabs to add to
     * @return The registered item
     */
    @SafeVarargs
    private static <T extends Item> T register(String name, Function<Item.Properties, T> factory, ResourceKey<CreativeModeTab>... tabs) {
        return register(name, factory, new Item.Properties(), tabs);
    }

    /**
     * Register an item. Optionally add the item to creative tabs
     *
     * @param name The unique ID string of the item
     * @param factory Item instance factory
     * @param properties Item properties
     * @param tabs Creative tabs to add to
     * @return The registered item
     */
    @SafeVarargs
    private static <T extends Item> T register(String name, Function<Item.Properties, T> factory, Item.Properties properties, ResourceKey<CreativeModeTab>... tabs) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, ForkRunners.id(name));
        T item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
        for (ResourceKey<CreativeModeTab> tab : tabs) {
            CreativeModeTabEvents.modifyOutputEvent(tab).register(output -> output.accept(item));
        }
        return item;
    }

    /**
     * Register a block item with the same identifier as its block. Optionally add the item to
     * creative tabs
     *
     * @param block Block to associate item with
     * @param tabs Creative tabs to add to
     * @return The registered item
     */
    @SafeVarargs
    private static BlockItem registerBlock(Block block, ResourceKey<CreativeModeTab>... tabs) {
        return registerBlock(block, BlockItem::new, new Item.Properties(), tabs);
    }

    /**
     * Register a block item with the same identifier as its block. Optionally add the item to
     * creative tabs
     *
     * @param block Block to associate item with
     * @param properties Additional item properties
     * @param tabs Creative tabs to add to
     * @return The registered item
     */
    @SafeVarargs
    private static BlockItem registerBlock(Block block, Item.Properties properties, ResourceKey<CreativeModeTab>... tabs) {
        return registerBlock(block, BlockItem::new, properties, tabs);
    }

    /**
     * Register a block item with the same identifier as its block. Optionally add the item to
     * creative tabs
     *
     * @param block Block to associate item with
     * @param factory BlockItem instance factory
     * @param tabs Creative tabs to add to
     * @return The registered item
     */
    @SafeVarargs
    private static <B extends Block, T extends BlockItem> T registerBlock(B block, BiFunction<B, Item.Properties, T> factory, ResourceKey<CreativeModeTab>... tabs) {
        return registerBlock(block, factory, new Item.Properties(), tabs);
    }

    /**
     * Register a block item with the same identifier as its block. Optionally add the item to
     * creative tabs
     *
     * @param block Block to associate item with
     * @param factory BlockItem instance factory
     * @param properties Additional item properties
     * @param tabs Creative tabs to add to
     * @return The registered item
     */
    @SafeVarargs
    private static <B extends Block, T extends BlockItem> T registerBlock(B block, BiFunction<B, Item.Properties, T> factory, Item.Properties properties, ResourceKey<CreativeModeTab>... tabs) {
        return register(
                BuiltInRegistries.BLOCK.getKey(block).getPath(),
                props -> factory.apply(block, props.requiredFeatures(block.requiredFeatures())),
                properties.useBlockDescriptionPrefix(),
                tabs
        );
    }
}
