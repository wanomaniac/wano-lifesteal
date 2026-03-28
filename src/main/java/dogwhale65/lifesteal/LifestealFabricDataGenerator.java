package dogwhale65.lifesteal;

import dogwhale65.lifesteal.datagen.ModEnchantmentProvider;
import dogwhale65.lifesteal.datagen.ModModelProvider;
import dogwhale65.lifesteal.datagen.ModRecipeProvider;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

public class LifestealFabricDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();
		
		pack.addProvider(ModRecipeProvider::new);
		pack.addProvider(ModModelProvider::new);
		pack.addProvider(ModEnchantmentProvider::new);
	}
}
