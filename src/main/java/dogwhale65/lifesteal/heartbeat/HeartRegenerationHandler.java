package dogwhale65.lifesteal.heartbeat;

import dogwhale65.lifesteal.LifestealFabric;
import dogwhale65.lifesteal.config.LifestealServerConfig;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Handles heart regeneration for players based on configuration settings
 */
public class HeartRegenerationHandler {
    
    private static final double HEART_VALUE = 2.0; // Health points per heart
    private static long lastRegenTick = 0;
    
    // Track last regeneration time for each player to prevent immediate regen after gaining hearts
    private static final Map<UUID, Long> playerLastRegenTime = new HashMap<>();
    
    /**
     * Register the heart regeneration handler
     */
    public static void register() {
        LifestealFabric.LOGGER.info("[LifeSteal] Registering heart regeneration handler...");
        
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            try {
                handleHeartRegeneration(server);
            } catch (Exception e) {
                LifestealFabric.LOGGER.error("[LifeSteal] Error in heart regeneration handler:", e);
            }
        });
        
        LifestealFabric.LOGGER.info("[LifeSteal] Heart regeneration handler registered successfully.");
    }
    
    /**
     * Handle heart regeneration for all online players
     */
    private static void handleHeartRegeneration(MinecraftServer server) {
        LifestealServerConfig config = LifestealServerConfig.getInstance();
        
        // Check if heart regeneration is enabled
        if (!config.isHeartRegenEnabled()) {
            return;
        }
        
        long currentTick = server.getTicks();
        
        // Check if enough ticks have passed since last regeneration
        if (currentTick - lastRegenTick < config.getHeartRegenFrequency()) {
            return;
        }
        
        boolean regeneratedAnyPlayer = false;
        
        // Iterate through all online players
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            if (shouldRegenerateHeart(player, config, currentTick)) {
                regenerateHeart(player, config);
                playerLastRegenTime.put(player.getUuid(), currentTick);
                regeneratedAnyPlayer = true;
                
                LifestealFabric.LOGGER.info("[LifeSteal] Regenerated 1 heart for player: " + player.getName().getString());
            }
        }
        
        if (regeneratedAnyPlayer) {
            lastRegenTick = currentTick;
        }
    }
    
    /**
     * Check if a player should regenerate a heart
     */
    private static boolean shouldRegenerateHeart(ServerPlayerEntity player, LifestealServerConfig config, long currentTick) {
        // Check if player has enough time since last regeneration
        Long lastRegen = playerLastRegenTime.get(player.getUuid());
        if (lastRegen != null && currentTick - lastRegen < config.getHeartRegenFrequency()) {
            return false;
        }
        
        var attribute = player.getAttributeInstance(EntityAttributes.MAX_HEALTH);
        if (attribute == null) {
            return false;
        }
        
        double currentMaxHealth = attribute.getBaseValue();
        double maxHealth = config.getMaxHealth();
        
        // Only regenerate if player is not at max health
        return currentMaxHealth < maxHealth;
    }
    
    /**
     * Regenerate a heart for the player
     */
    private static void regenerateHeart(ServerPlayerEntity player, LifestealServerConfig config) {
        var attribute = player.getAttributeInstance(EntityAttributes.MAX_HEALTH);
        if (attribute == null) {
            return;
        }
        
        double currentMaxHealth = attribute.getBaseValue();
        double newMaxHealth = Math.min(currentMaxHealth + (HEART_VALUE * config.getHeartRegenAmount()), config.getMaxHealth());
        
        attribute.setBaseValue(newMaxHealth);
        
        // Ensure player's current health doesn't exceed new max health
        if (player.getHealth() > newMaxHealth) {
            player.setHealth((float) newMaxHealth);
        }
        
        // Send message to player about heart regeneration
        player.sendMessage(
            net.minecraft.text.Text.literal("§aYou feel your life force returning! +1 Heart"),
            false
        );
    }
    
    /**
     * Reset the regeneration cooldown for a player (call when player gains hearts through other means)
     */
    public static void resetPlayerRegenCooldown(UUID playerId) {
        playerLastRegenTime.put(playerId, System.currentTimeMillis());
    }
}