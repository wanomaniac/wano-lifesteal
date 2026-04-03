package dogwhale65.lifesteal;

import dogwhale65.lifesteal.util.PlayerNbtUtil;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dogwhale65.lifesteal.command.ModCommandBrigadier;
import dogwhale65.lifesteal.config.LifestealServerConfig;
import dogwhale65.lifesteal.death.DeathEventHandler;
import dogwhale65.lifesteal.enchantment.ModEnchantments;
import dogwhale65.lifesteal.heartbeat.HeartRegenerationHandler;
import dogwhale65.lifesteal.item.ModItems;


public class LifestealFabric implements ModInitializer {
    public static PlayerNbtUtil utils = null;
	public static final String MOD_ID = "lifesteal-fabric";
    public static MinecraftServer CURRENT_SERVER;

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("[LifeSteal] Starting mod initialization...");
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            CURRENT_SERVER = server;
            utils = new PlayerNbtUtil(server);
        });
		
		try {
			// Initialize server configuration only
			LOGGER.info("[LifeSteal] Loading server configuration...");
			LifestealServerConfig.getInstance();
			LOGGER.info("[LifeSteal] Server configuration loaded successfully.");
			
			LOGGER.info("[LifeSteal] Registering mod items...");
			ModItems.registerModItems();
			LOGGER.info("[LifeSteal] Mod items registered successfully.");
			LOGGER.info("[DEBUG] Life Beacon item instance: " + ModItems.LIFE_BEACON);
			
			LOGGER.info("[LifeSteal] Registering mod enchantments...");
			ModEnchantments.registerModEnchantments();
			LOGGER.info("[LifeSteal] Mod enchantments registered successfully.");
			
			LOGGER.info("[LifeSteal] Registering commands...");
			CommandRegistrationCallback.EVENT.register((dispatcher, dedicated, environment) -> {
				try {

					ModCommandBrigadier.register(dispatcher);
					LOGGER.info("[LifeSteal] Commands registered successfully.");
				} catch (Exception e) {
					LOGGER.error("[LifeSteal] Error registering commands:", e);
					throw e;
				}
			});
			
			LOGGER.info("[LifeSteal] Registering death event handler...");
			DeathEventHandler.register();
			LOGGER.info("[LifeSteal] Death event handler registered successfully.");
			
			LOGGER.info("[LifeSteal] Registering heart regeneration handler...");
			HeartRegenerationHandler.register();
			LOGGER.info("[LifeSteal] Heart regeneration handler registered successfully.");
			
			LOGGER.info("[LifeSteal] LifeStealFabric initialization completed successfully.");
		} catch (Exception e) {
			LOGGER.error("[LifeSteal] CRITICAL ERROR during mod initialization:", e);
			throw e;
		}
	}
}