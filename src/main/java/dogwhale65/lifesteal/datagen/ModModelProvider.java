package dogwhale65.lifesteal.datagen;

import dogwhale65.lifesteal.item.ModItems;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.client.data.BlockStateModelGenerator;
import net.minecraft.client.data.ItemModelGenerator;
import net.minecraft.client.data.Models;
import net.minecraft.client.data.Model;
import net.minecraft.util.Identifier;
import java.util.Optional;
import dogwhale65.lifesteal.LifestealFabric;

public class ModModelProvider extends FabricModelProvider {

    public ModModelProvider(FabricDataOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockStateModelGenerator blockStateModelGenerator) {
        // Implement block state model generation here if needed
    }

    @Override
    public void generateItemModels(ItemModelGenerator itemModelGenerator) {
        itemModelGenerator.register(ModItems.HEART, Models.GENERATED);
        itemModelGenerator.register(ModItems.HEART_FRAG, Models.GENERATED);
        
        // Register the Life Beacon with a custom model
        // This tells the data generator to create a model that references our custom 3D model
        Model lifeBeaconModel = new Model(
            Optional.of(Identifier.of(LifestealFabric.MOD_ID, "item/life_beacon_3d")),
            Optional.empty()
        );
        itemModelGenerator.register(ModItems.LIFE_BEACON, lifeBeaconModel);
    }

}