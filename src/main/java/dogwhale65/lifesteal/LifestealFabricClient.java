package dogwhale65.lifesteal;

import net.fabricmc.api.ClientModInitializer;
import dogwhale65.lifesteal.config.ClientSettingsManager;

/**
 * Client-side mod initializer - only runs on the client
 */
public class LifestealFabricClient implements ClientModInitializer {
    
    @Override
    public void onInitializeClient() {
        LifestealFabric.LOGGER.info("[LifeSteal] Initializing client settings manager...");
        ClientSettingsManager.getInstance();
        LifestealFabric.LOGGER.info("[LifeSteal] Client settings manager initialized successfully.");
    }
}