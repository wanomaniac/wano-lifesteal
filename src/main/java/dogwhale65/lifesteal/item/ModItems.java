package dogwhale65.lifesteal.item;

import java.util.List;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import dogwhale65.lifesteal.LifestealFabric;
import dogwhale65.lifesteal.config.LifestealServerConfig;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

public class ModItems {

    public static Item HEART;
    public static Item HEART_FRAG;
    public static Item LIFE_BEACON;


    private static Item registerItem(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(LifestealFabric.MOD_ID, name), item);
    }
    
    public static void registerModItems() {
            LifestealFabric.LOGGER.info("Registering Mod Items for " + LifestealFabric.MOD_ID);
            
            LifestealServerConfig config = LifestealServerConfig.getInstance();
            LifestealFabric.LOGGER.info("[DEBUG] Heart item enabled: " + config.isHeartItemEnabled());
            LifestealFabric.LOGGER.info("[DEBUG] Heart fragments enabled: " + config.isHeartFragmentsEnabled());
            LifestealFabric.LOGGER.info("[DEBUG] Heart crafting enabled: " + config.isHeartCraftingEnabled());
            
            try {
                // In Minecraft 1.21.6, items need their registry key set before construction
                // First register the items, then add to creative tab
                if (config.isHeartItemEnabled()) {
                    LifestealFabric.LOGGER.info("[DEBUG] Registering Heart Item");
                    HEART = registerItem("heart_item", new HeartItem(new Item.Settings()
                        .registryKey(RegistryKey.of(RegistryKeys.ITEM, Identifier.of(LifestealFabric.MOD_ID, "heart_item")))
                        .component(DataComponentTypes.LORE, new LoreComponent(
                            List.of(Text.literal("Right-Click to equip a heart!").formatted(Formatting.DARK_GRAY))
                        ))));
                } else {
                    LifestealFabric.LOGGER.info("[DEBUG] Heart Item is disabled, skipping registration");
                }
                
                if (config.isHeartFragmentsEnabled()) {
                    LifestealFabric.LOGGER.info("[DEBUG] Registering Heart Fragment");
                    HEART_FRAG = registerItem("heart_fragment", new HeartFragmentItem(new Item.Settings()
                        .registryKey(RegistryKey.of(RegistryKeys.ITEM, Identifier.of(LifestealFabric.MOD_ID, "heart_fragment")))
                        .component(DataComponentTypes.LORE, new LoreComponent(
                            List.of(Text.literal("Use 4 of these to craft a heart!").formatted(Formatting.DARK_GRAY))
                        ))));
                } else {
                    LifestealFabric.LOGGER.info("[DEBUG] Heart Fragment is disabled, skipping registration");
                }
                
                // Life Beacon is always registered as it's essential for the revive functionality
                LIFE_BEACON = registerItem("life_beacon", new LifeBeaconItem(new Item.Settings()
                    .registryKey(RegistryKey.of(RegistryKeys.ITEM, Identifier.of(LifestealFabric.MOD_ID, "life_beacon")))
                    .component(DataComponentTypes.LORE, new LoreComponent(
                        List.of(Text.literal("Right-Click this to bring someone back to life!").formatted(Formatting.DARK_GRAY))
                    ))));
                
                LifestealFabric.LOGGER.info("Items registered successfully");
                
                // Add items to creative tab based on config
                ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(entries -> {
                    if (config.isHeartItemEnabled() && HEART != null) {
                        entries.add(HEART);
                        LifestealFabric.LOGGER.info("[DEBUG] Added Heart Item to creative tab");
                    }
                    if (config.isHeartFragmentsEnabled() && HEART_FRAG != null) {
                        entries.add(HEART_FRAG);
                        LifestealFabric.LOGGER.info("[DEBUG] Added Heart Fragment to creative tab");
                    }
                    entries.add(LIFE_BEACON);
                });
                
                LifestealFabric.LOGGER.info("Items added to creative tab");
            } catch (Exception e) {
                LifestealFabric.LOGGER.error("Error registering items:", e);
                throw e;
            }
        }



}