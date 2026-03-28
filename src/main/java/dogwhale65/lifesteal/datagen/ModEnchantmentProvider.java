package dogwhale65.lifesteal.datagen;

import dogwhale65.lifesteal.LifestealFabric;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.EnchantmentTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

import java.util.concurrent.CompletableFuture;

public class ModEnchantmentProvider extends FabricTagProvider<Enchantment> {
    public ModEnchantmentProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
        super(output, RegistryKeys.ENCHANTMENT, registryLookup);
    }

    @Override
    protected void configure(RegistryWrapper.WrapperLookup registries) {
        LifestealFabric.LOGGER.info("Generating LifeSteal enchantment tags...");
        
        // This provider is kept for compatibility but the enchantment is defined via JSON
        // The actual enchantment definition is in src/main/resources/data/lifesteal-fabric/enchantment/lifesteal.json
        
        LifestealFabric.LOGGER.info("LifeSteal enchantment tags generated successfully.");
    }
}