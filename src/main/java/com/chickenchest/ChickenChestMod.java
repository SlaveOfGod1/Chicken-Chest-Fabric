package com.chickenchest;

import java.util.Set;
import java.util.function.Function;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ChickenChestMod implements ModInitializer {
    public static final String MOD_ID = "chicken_chest";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Item CHICKEN_BONES;
    public static Block CHICKEN_CHEST;
    public static BlockEntityType<ChickenChestBlockEntity> CHICKEN_CHEST_BLOCK_ENTITY;
    public static MenuType<ChickenChestMenu> CHICKEN_CHEST_MENU;

    public static SoundEvent OPEN_SOUND;
    public static SoundEvent CLOSE_SOUND;
    public static SoundEvent PLACE_SOUND;

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    private static SoundEvent registerSound(String name) {
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id(name), SoundEvent.createVariableRangeEvent(id(name)));
    }

    @Override
    public void onInitialize() {
        LOGGER.info("Initializing Chicken Chest Mod!");

        OPEN_SOUND = registerSound("open");
        CLOSE_SOUND = registerSound("close");
        PLACE_SOUND = registerSound("chickenchestplace");

        CHICKEN_BONES = registerItem("chicken_bones", Item::new, new Item.Properties());

        CHICKEN_CHEST = registerBlock("chicken_chest", ChickenChestBlock::new, BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .strength(2.0f, 3.0f)
                .sound(SoundType.WOOD)
                .pushReaction(PushReaction.IMMOVEABLE));

        registerItem("chicken_chest", settings -> new BlockItem(CHICKEN_CHEST, settings), new Item.Properties());

        CHICKEN_CHEST_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
                id("chicken_chest"),
                new BlockEntityType<>(ChickenChestBlockEntity::new, Set.of(CHICKEN_CHEST)));

        CHICKEN_CHEST_MENU = Registry.register(BuiltInRegistries.MENU,
                id("chicken_chest"),
                new MenuType<>(ChickenChestMenu::new, FeatureFlagSet.of()));

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
                .register((output) -> {
                    output.accept(new ItemStack(CHICKEN_CHEST));
                });

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS)
                .register((output) -> {
                    output.accept(new ItemStack(CHICKEN_BONES));
                });

        ResourceKey<LootTable> chickenLootTable = ResourceKey.create(
                Registries.LOOT_TABLE, Identifier.withDefaultNamespace("entities/chicken"));

        LootTableEvents.MODIFY.register((resourceKey, lootTableBuilder, source, registries) -> {
            if (source.isBuiltin() && chickenLootTable.equals(resourceKey)) {
                lootTableBuilder.withPool(LootPool.lootPool()
                        // 26.3: rolls are a holder-wrapped ContextIntProvider.
                        .setRolls(ContextIntProviders.exactly(1))
                        .add(LootItem.lootTableItem(CHICKEN_BONES))
                        .when(LootItemRandomChanceCondition.randomChance(0.05f)));
            }
        });

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            LOGGER.info("Chicken Chest Mod loaded successfully!");
        });
    }

    private static <T extends Item> T registerItem(String name, Function<Item.Properties, T> factory, Item.Properties settings) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(name));
        T item = factory.apply(settings.setId(key));
        Registry.register(BuiltInRegistries.ITEM, key, item);
        return item;
    }

    private static Block registerBlock(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, id(name));
        Block block = factory.apply(properties.setId(key));
        return Registry.register(BuiltInRegistries.BLOCK, key, block);
    }
}
