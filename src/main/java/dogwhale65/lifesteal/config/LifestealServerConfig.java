package dogwhale65.lifesteal.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dogwhale65.lifesteal.LifestealFabric;
import net.fabricmc.loader.api.FabricLoader;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Server-side configuration for the Lifesteal mod
 * This config only exists on the server and clients don't need to match it
 */
public class LifestealServerConfig {

    public int maxHearts = 20;
    public int minHearts = 1; // Minimum hearts a player can have
    public boolean enableReviveBeacon = true;
    public boolean enableDeathPenalty = true;
    public int reviveHearts = 3;
    public String deathBanType = "BAN"; // "BAN" or "SPECTATOR"
    public boolean fullHeartOnUse = true; // true = full heart, false = empty heart
    public String withdrawFullInventoryAction = "DROP"; // "DROP" or "CANCEL"

    public boolean shouldEntitiesAffectHealth = false;

    // --- Final Death Customization ---
    public String finalDeathMessage = "§cYou have run out of hearts!";
    public String finalDeathSound = "minecraft:entity.wither.death";
    public String finalDeathParticle = "minecraft:explosion";
    public String[] finalDeathActions = new String[]{"lightning"}; // e.g., ["firework", "lightning"]

    // --- Beacon of Life Improvements ---
    public int reviveCost = 0; // Number of hearts/items required to revive
    public int reviveCooldownSeconds = 0; // Cooldown in seconds for reviving a player

    // --- Timed Revivals ---
    public boolean enableTimedRevival = false; // Enable timed revival sequence
    public int timedRevivalDelaySeconds = 60; // Delay in seconds before revival completes

    // --- Enhanced Deathban & Revive Sequence Config ---
    public boolean enableDeathbanSequence = true; // Enable advanced deathban sequence
    public int deathbanSequenceStepCount = 3; // Number of steps in deathban sequence
    public int deathbanSequenceStepDelaySeconds = 10; // Delay between steps in seconds

    // --- Version 1.4 Miscellaneous ---
    public boolean enableLifeStealEnchantment = false; // Toggle LifeSteal enchantment mode
    public boolean enableKillRewards = true; // Toggle kill rewards
    public boolean requireEnchantmentForHeartTransfer = false; // Require LifeSteal enchantment for heart transfers
    public String deathSoundEffect = "minecraft:entity.player.death"; // Sound effect for death
    public String deathbanSoundEffect = "minecraft:entity.wither.death"; // Sound effect for deathban
    
    // --- Version 1.5 New Config Options ---
    public boolean disableNaturalHeartLoss = false; // Disable heart loss from natural causes (falling, etc.)
    public String normalDeathSound = "minecraft:entity.player.death"; // Normal death sound (not final death)
    public boolean displayRecipesAsText = false; // Display LifeSteal recipes as text in chat vs UI (default false for UI)

    // --- Version 1.2 Config Enhancements ---
    public boolean doHeartGain = true; // Enable heart gain on kills
    public int heartGainAmount = 1; // Hearts gained per kill
    public boolean doHeartLoss = true; // Enable heart loss on death
    public int heartLossAmount = 1; // Hearts lost per death
    public boolean enableHeartFragments = true; // Enable heart fragments
    public int defaultHearts = 20; // Default hearts for new players
    public boolean doHeartRegen = false; // Enable heart regeneration
    public int heartRegenAmount = 1; // Hearts regenerated per interval
    public int heartRegenFrequency = 6000; // Regeneration frequency in ticks (default 5 minutes)
    public boolean enableHeartItem = true; // Enable heart items
    public boolean doHeartCrafting = true; // Enable heart crafting recipes
    public int defaultRevivalHearts = 3; // Hearts given to revived players
    public boolean enableWithdrawCommand = true; // Enable withdraw command
    public boolean enableReviveCommand = true; // Enable revive command
    public boolean enableDeathBanCommand = true; // Enable deathban command
    public boolean enableTestCommand = true; // Enable test command
    public boolean enableLifestealCommand = true; // Enable main lifesteal command
    public String[] customBanMessages = new String[]{
        "§cYou have run out of hearts!",
        "§cYour life force has been depleted!",
        "§cThe lifesteal has claimed you!"
    }; // Customizable ban messages
    public String[] customSpectatorMessages = new String[]{
        "§cYou have run out of hearts!",
        "§cYour life force has been depleted!",
        "§cThe lifesteal has claimed you!"
    }; // Customizable spectator messages

    private static LifestealServerConfig instance;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String CONFIG_FILE_NAME = "lifesteal-config.json";

    public static LifestealServerConfig getInstance() {
        if (instance == null) {
            instance = loadConfig();
        }
        return instance;
    }

    private static LifestealServerConfig loadConfig() {
        Path configPath = FabricLoader.getInstance().getConfigDir().resolve(CONFIG_FILE_NAME);

        if (Files.exists(configPath)) {
            try (FileReader reader = new FileReader(configPath.toFile())) {
                LifestealServerConfig config = GSON.fromJson(reader, LifestealServerConfig.class);
                if (config != null) {
                    LifestealFabric.LOGGER.info("Loaded server configuration from " + configPath);
                    return config;
                }
            } catch (IOException e) {
                LifestealFabric.LOGGER.error("Failed to load server configuration from " + configPath, e);
            }
        }

        // Create default config if it doesn't exist or failed to load
        LifestealServerConfig defaultConfig = new LifestealServerConfig();
        defaultConfig.saveConfig();
        LifestealFabric.LOGGER.info("Created default server configuration at " + configPath);
        return defaultConfig;
    }

    public void saveConfig() {
        Path configPath = FabricLoader.getInstance().getConfigDir().resolve(CONFIG_FILE_NAME);

        try {
            // Create config directory if it doesn't exist
            Files.createDirectories(configPath.getParent());

            try (FileWriter writer = new FileWriter(configPath.toFile())) {
                GSON.toJson(this, writer);
                LifestealFabric.LOGGER.info("Saved server configuration to " + configPath);
            }
        } catch (IOException e) {
            LifestealFabric.LOGGER.error("Failed to save server configuration to " + configPath, e);
        }
    }

    public void reloadConfig() {
        instance = loadConfig();
    }

    // Convenience methods
    public int getMaxHearts() {
        return maxHearts;
    }

    public double getMaxHealth() {
        return maxHearts * 2.0;
    }

    public int getMinHearts() {
        return minHearts;
    }

    public boolean isReviveBeaconEnabled() {
        return enableReviveBeacon;
    }

    public boolean isDeathPenaltyEnabled() {
        return enableDeathPenalty;
    }

    public int getReviveHearts() {
        return reviveHearts;
    }

    public String getDeathBanType() {
        return deathBanType;
    }

    public boolean isDeathBanTypeSpectator() {
        return "SPECTATOR".equalsIgnoreCase(deathBanType);
    }

    public boolean isDeathBanTypeBan() {
        return "BAN".equalsIgnoreCase(deathBanType);
    }

    public boolean isFullHeartOnUse() {
        return fullHeartOnUse;
    }

    public String getWithdrawFullInventoryAction() {
        return withdrawFullInventoryAction;
    }

    public boolean isWithdrawFullInventoryActionDrop() {
        return "DROP".equalsIgnoreCase(withdrawFullInventoryAction);
    }

    public boolean isWithdrawFullInventoryActionCancel() {
        return "CANCEL".equalsIgnoreCase(withdrawFullInventoryAction);
    }

    // --- Final Death Customization Getters ---
    public String getFinalDeathMessage() { return finalDeathMessage; }
    public String getFinalDeathSound() { return finalDeathSound; }
    public String getFinalDeathParticle() { return finalDeathParticle; }
    public String[] getFinalDeathActions() { return finalDeathActions; }

    // --- Beacon of Life Improvements Getters ---
    public int getReviveCost() { return reviveCost; }
    public int getReviveCooldownSeconds() { return reviveCooldownSeconds; }

    // --- Timed Revivals Getters ---
    public boolean isTimedRevivalEnabled() { return enableTimedRevival; }
    public int getTimedRevivalDelaySeconds() { return timedRevivalDelaySeconds; }

    // --- Enhanced Deathban & Revive Sequence Config Getters ---
    public boolean isDeathbanSequenceEnabled() { return enableDeathbanSequence; }
    public int getDeathbanSequenceStepCount() { return deathbanSequenceStepCount; }
    public int getDeathbanSequenceStepDelaySeconds() { return deathbanSequenceStepDelaySeconds; }

    // --- Version 1.2 Config Enhancement Getters ---
    public boolean isHeartGainEnabled() { return doHeartGain; }
    public int getHeartGainAmount() { return heartGainAmount; }
    public boolean isHeartLossEnabled() { return doHeartLoss; }
    public int getHeartLossAmount() { return heartLossAmount; }
    public boolean isHeartFragmentsEnabled() { return enableHeartFragments; }
    public int getDefaultHearts() { return defaultHearts; }
    public boolean isHeartRegenEnabled() { return doHeartRegen; }
    public int getHeartRegenAmount() { return heartRegenAmount; }
    public int getHeartRegenFrequency() { return heartRegenFrequency; }
    public String[] getCustomSpectatorMessages() { return customSpectatorMessages; }
    
    public String getRandomDeathbanMessage() {
        if (customBanMessages.length == 0) {
            return "§cYou have run out of hearts!";
        }
        int randomIndex = (int) (Math.random() * customBanMessages.length);
        return customBanMessages[randomIndex];
    }
    
    public String getRandomSpectatorMessage() {
        if (customSpectatorMessages.length == 0) {
            return "§cYou have run out of hearts!";
        }
        int randomIndex = (int) (Math.random() * customSpectatorMessages.length);
        return customSpectatorMessages[randomIndex];
    }
    public boolean isHeartItemEnabled() { return enableHeartItem; }
    public boolean isHeartCraftingEnabled() { return doHeartCrafting; }
    public int getDefaultRevivalHearts() { return defaultRevivalHearts; }
    public boolean isWithdrawCommandEnabled() { return enableWithdrawCommand; }
    public boolean isReviveCommandEnabled() { return enableReviveCommand; }
    public boolean isDeathBanCommandEnabled() { return enableDeathBanCommand; }
    public boolean isTestCommandEnabled() { return enableTestCommand; }
    public boolean isLifestealCommandEnabled() { return enableLifestealCommand; }
    public String[] getCustomBanMessages() { return customBanMessages; }

    public boolean shouldEntitiesAffectHealth() { return shouldEntitiesAffectHealth; }


    // --- Version 1.4 Miscellaneous Getters ---
    public boolean isLifeStealEnchantmentEnabled() { return enableLifeStealEnchantment; }
    public boolean isKillRewardsEnabled() { return enableKillRewards; }
    public boolean requireEnchantmentForHeartTransfer() { return requireEnchantmentForHeartTransfer; }
    public String getDeathSoundEffect() { return deathSoundEffect; }
    public String getDeathbanSoundEffect() { return deathbanSoundEffect; }
    
    // --- Version 1.5 New Config Option Getters ---
    public boolean isNaturalHeartLossDisabled() { return disableNaturalHeartLoss; }
    public String getNormalDeathSound() { return normalDeathSound; }
    public boolean shouldDisplayRecipesAsText() { return displayRecipesAsText; }
    
    // --- Version 1.5 New Config Option Setters ---
    public void setDisableNaturalHeartLoss(boolean disable) { this.disableNaturalHeartLoss = disable; }
    public void setNormalDeathSound(String sound) { this.normalDeathSound = sound; }
    public void setDisplayRecipesAsText(boolean displayAsText) { this.displayRecipesAsText = displayAsText; }
}