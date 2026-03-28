package dogwhale65.lifesteal.enchantment;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import dogwhale65.lifesteal.LifestealFabric;

public class ModEnchantments {
    public static final RegistryKey<Enchantment> LIFE_STEAL_KEY = RegistryKey.of(RegistryKeys.ENCHANTMENT, 
        Identifier.of(LifestealFabric.MOD_ID, "lifesteal"));

    public static void registerModEnchantments() {
        LifestealFabric.LOGGER.info("Registering Mod Enchantments for " + LifestealFabric.MOD_ID);
        
        try {
            // For now, we'll just log that the enchantment key is registered
            // The actual enchantment registration will be handled through JSON data files
            LifestealFabric.LOGGER.info("LifeSteal Enchantment key registered successfully");
        } catch (Exception e) {
            LifestealFabric.LOGGER.error("Error registering enchantments:", e);
            throw e;
        }
    }
}