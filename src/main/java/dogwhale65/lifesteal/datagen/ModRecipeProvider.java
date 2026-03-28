package dogwhale65.lifesteal.datagen;

import dogwhale65.lifesteal.item.ModItems;
import dogwhale65.lifesteal.config.LifestealServerConfig;
import dogwhale65.lifesteal.LifestealFabric;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.data.recipe.RecipeExporter;
import net.minecraft.data.recipe.RecipeGenerator;
import net.minecraft.data.recipe.ShapedRecipeJsonBuilder;
import net.minecraft.item.Items;
import net.minecraft.recipe.book.RecipeCategory;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends FabricRecipeProvider {
    public ModRecipeProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected RecipeGenerator getRecipeGenerator(RegistryWrapper.WrapperLookup registryLookup, RecipeExporter exporter) {
        return new RecipeGenerator(registryLookup, exporter) {
            @Override
            public void generate() {
                var itemLookup = registryLookup.getOrThrow(RegistryKeys.ITEM);
                
                // Get config to check if crafting is enabled
                LifestealServerConfig config = LifestealServerConfig.getInstance();
                LifestealFabric.LOGGER.info("[DEBUG] Generating recipes - Heart crafting enabled: " + config.isHeartCraftingEnabled());
                LifestealFabric.LOGGER.info("[DEBUG] Generating recipes - Heart item enabled: " + config.isHeartItemEnabled());
                LifestealFabric.LOGGER.info("[DEBUG] Generating recipes - Heart fragments enabled: " + config.isHeartFragmentsEnabled());
                
                // Life Beacon recipe is always generated as it's essential for revive functionality
                ShapedRecipeJsonBuilder.create(itemLookup, RecipeCategory.MISC, ModItems.LIFE_BEACON, 1)
                        .pattern("NHN")
                        .pattern("HRH")
                        .pattern("NHN")
                        .input('N', Items.NETHERITE_BLOCK)
                        .input('R', Items.RECOVERY_COMPASS)
                        .input('H', ModItems.HEART)
                        .criterion(hasItem(Items.RECOVERY_COMPASS), conditionsFromItem(Items.RECOVERY_COMPASS))
                        .criterion(hasItem(ModItems.HEART), conditionsFromItem(ModItems.HEART))
                        .offerTo(exporter);
                LifestealFabric.LOGGER.info("[DEBUG] Generated Life Beacon recipe");

                // Only generate heart recipes if crafting is enabled and items are enabled
                if (config.isHeartCraftingEnabled()) {
                    if (config.isHeartItemEnabled() && ModItems.HEART != null) {
                        LifestealFabric.LOGGER.info("[DEBUG] Generating Heart Item recipe");
                        ShapedRecipeJsonBuilder.create(itemLookup, RecipeCategory.MISC, ModItems.HEART, 1)
                                .pattern("NHN")
                                .pattern("HEH")
                                .pattern("NHN")
                                .input('E', Items.ENCHANTED_GOLDEN_APPLE)
                                .input('N', Items.NETHER_STAR)
                                .input('H', ModItems.HEART_FRAG)
                                .criterion(hasItem(Items.ENCHANTED_GOLDEN_APPLE), conditionsFromItem(Items.ENCHANTED_GOLDEN_APPLE))
                                .criterion(hasItem(ModItems.HEART_FRAG), conditionsFromItem(ModItems.HEART_FRAG))
                                .offerTo(exporter);
                    } else {
                        LifestealFabric.LOGGER.info("[DEBUG] Heart Item recipe skipped - item disabled or not registered");
                    }

                    if (config.isHeartFragmentsEnabled() && ModItems.HEART_FRAG != null) {
                        LifestealFabric.LOGGER.info("[DEBUG] Generating Heart Fragment recipe");
                        ShapedRecipeJsonBuilder.create(itemLookup, RecipeCategory.MISC, ModItems.HEART_FRAG, 1)
                                .pattern("DDD")
                                .pattern("DTD")
                                .pattern("DDD")
                                .input('D', Items.DIAMOND_BLOCK)
                                .input('T', Items.TOTEM_OF_UNDYING)
                                .criterion(hasItem(Items.TOTEM_OF_UNDYING), conditionsFromItem(Items.TOTEM_OF_UNDYING))
                                .criterion(hasItem(Items.DIAMOND_BLOCK), conditionsFromItem(Items.DIAMOND_BLOCK))
                                .offerTo(exporter);
                    } else {
                        LifestealFabric.LOGGER.info("[DEBUG] Heart Fragment recipe skipped - item disabled or not registered");
                    }
                } else {
                    LifestealFabric.LOGGER.info("[DEBUG] Heart crafting is disabled, skipping all heart recipes");
                }
            }
        };
    }

    @Override
    public String getName() {
        return "Lifesteal Fabric Recipes";
    }
}