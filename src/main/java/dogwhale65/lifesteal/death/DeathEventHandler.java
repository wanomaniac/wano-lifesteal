package dogwhale65.lifesteal.death;

import dogwhale65.lifesteal.item.ModItems;
import dogwhale65.lifesteal.config.LifestealServerConfig;
import dogwhale65.lifesteal.LifestealFabric;
import dogwhale65.lifesteal.enchantment.ModEnchantments;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.server.BannedPlayerEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.GameMode;
import net.minecraft.world.rule.GameRules;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DeathEventHandler {

    // Constants
    private static final double HEART_VALUE = 2.0; // Health points per heart
    private static final double DEFAULT_HEARTS = 6.0; // Default hearts for reset
    private static final double MAX_HEALTH_FOR_ITEM_DROP = 40.0; // Max health before dropping items instead of increasing

    // Track players who need health reduction after respawn
    private static final Map<UUID, Boolean> playersToReduceHealth = new HashMap<>();

    // Track players who should be put in spectator mode after respawn
    private static final Map<UUID, Boolean> playersToSpectate = new HashMap<>();



    // Register events
    public static void register() {
        // Register the death event
        ServerLivingEntityEvents.AFTER_DEATH.register((livingEntity, damageSource) -> {

            if (livingEntity instanceof ServerPlayerEntity player) {

                if(LifestealServerConfig.getInstance().shouldEntitiesAffectHealth()){
                handlePlayerDeath(player);
                }

                // Play death sound effect
                String sound = LifestealServerConfig.getInstance().getNormalDeathSound();
                player.playSound(net.minecraft.sound.SoundEvent.of(net.minecraft.util.Identifier.of(sound)), 1.0F, 1.0F);

                // Kill rewards toggle
                if (player.getAttacker() instanceof ServerPlayerEntity attacker) {
                    if(!LifestealServerConfig.getInstance().shouldEntitiesAffectHealth()){
                        handlePlayerDeath(player);
                    }

                    if (LifestealServerConfig.getInstance().isKillRewardsEnabled()) {
                        // Check if we require enchantment for heart transfer
                        if (LifestealServerConfig.getInstance().requireEnchantmentForHeartTransfer()) {
                            // Only give hearts if the weapon has LifeSteal enchantment
                            if (hasLifeStealEnchantment(attacker)) {
                                LifestealFabric.LOGGER.info("[DEBUG] Giving heart reward to " + attacker.getName().getString() + " (enchantment required)");
                                giveHeartReward(attacker);
                                
                                // Check for LifeSteal enchantment bonus
                                checkLifeStealEnchantment(attacker, player);
                            } else {
                                LifestealFabric.LOGGER.info("[DEBUG] Heart reward blocked - weapon doesn't have LifeSteal enchantment");
                            }
                        } else {
                            // Normal behavior - give hearts on any kill
                            LifestealFabric.LOGGER.info("[DEBUG] Giving heart reward to " + attacker.getName().getString() + " (normal mode)");
                            giveHeartReward(attacker);
                            
                            // Check for LifeSteal enchantment bonus
                            checkLifeStealEnchantment(attacker, player);
                        }
                    }
                    // When kill rewards are disabled, don't give any rewards
                }
            }
        });

        // Register the respawn event to apply health reduction after respawn
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            UUID playerId = newPlayer.getUuid();

            // Handle health reduction for normal deaths
            if (playersToReduceHealth.containsKey(playerId)) {
                // Apply the health reduction after respawn
                var attribute = newPlayer.getAttributeInstance(EntityAttributes.MAX_HEALTH);
                if (attribute != null) {
                    double currentMaxHealth = attribute.getBaseValue();
                    double newMaxHealth = currentMaxHealth - HEART_VALUE;
                    attribute.setBaseValue(newMaxHealth);
                    newPlayer.setHealth((float) newMaxHealth);
                }
                // Remove from tracking map
                playersToReduceHealth.remove(playerId);
            }

            // Handle spectator mode transition for final deaths
            if (playersToSpectate.containsKey(playerId)) {
                // Put player in spectator mode after respawn
                newPlayer.changeGameMode(GameMode.SPECTATOR);

                // Reset hearts for potential revive
                var attribute = newPlayer.getAttributeInstance(EntityAttributes.MAX_HEALTH);
                if (attribute != null) {
                    attribute.setBaseValue(DEFAULT_HEARTS);
                    newPlayer.setHealth((float) DEFAULT_HEARTS);
                }

                // Send message to player
                String spectatorMessage = LifestealServerConfig.getInstance().getRandomSpectatorMessage();
                newPlayer.sendMessage(Text.literal(spectatorMessage), false);

                // Broadcast message to server
                MinecraftServer server = newPlayer.getEntityWorld().getServer();
                if (server != null) {
                    server.getPlayerManager().broadcast(
                        Text.literal("§c" + newPlayer.getName().getString() + " has run out of hearts and is now spectating!"),
                        false
                    );
                    // Play deathban sound effect
                    String sound = LifestealServerConfig.getInstance().getDeathbanSoundEffect();
                    newPlayer.playSound(net.minecraft.sound.SoundEvent.of(net.minecraft.util.Identifier.of(sound)), 1.0F, 1.0F);
                }

                // Remove from tracking map
                playersToSpectate.remove(playerId);
            }
        });

        // Register the death message event
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, damage) -> {
            if (entity instanceof ServerPlayerEntity serverPlayer) {
                if (serverPlayer.isSpectator()) {
                    // Suppress death messages for spectator players completely
                    ((ServerWorld) serverPlayer.getEntityWorld()).getGameRules().setValue(GameRules.SHOW_DEATH_MESSAGES, false, serverPlayer.getEntityWorld().getServer());
                    // Don't broadcast anything for spectator deaths
                    ((ServerWorld) serverPlayer.getEntityWorld()).getGameRules().setValue(GameRules.SHOW_DEATH_MESSAGES,true, serverPlayer.getEntityWorld().getServer());
                } else if (isFullDead(serverPlayer)) {
                    // Suppress the default death message for final deaths
                    ((ServerWorld) serverPlayer.getEntityWorld()).getGameRules().setValue(GameRules.SHOW_DEATH_MESSAGES, false, serverPlayer.getEntityWorld().getServer());
                    serverPlayer.getEntityWorld().getServer().getPlayerManager().broadcast(createCustomDeathMessage(serverPlayer.getName().getString()), false);
                    ((ServerWorld) serverPlayer.getEntityWorld()).getGameRules().setValue(GameRules.SHOW_DEATH_MESSAGES, true, serverPlayer.getEntityWorld().getServer());
                }
            }
            return true; // Allow death to proceed
        });
    }
    private static boolean isFullDead(ServerPlayerEntity player) {
        var attribute = player.getAttributeInstance(EntityAttributes.MAX_HEALTH);
        if (attribute == null) return true;

        double currentMaxHealth = attribute.getBaseValue();

        if (currentMaxHealth <= HEART_VALUE) {
            return true;
        } else {
            return false;
        }

    }

    public static Text createCustomDeathMessage(String playerName) {
        // Create a custom message with color styling
        return Text.literal(playerName)
                .setStyle(Style.EMPTY.withColor(Formatting.RED))
                .append(Text.literal(" has met their demise").setStyle(Style.EMPTY.withColor(Formatting.GRAY)));
    }

    // Handle death logic (mark for health reduction or ban if at 1 heart)
    private static void handlePlayerDeath(ServerPlayerEntity player) {
        var attribute = player.getAttributeInstance(EntityAttributes.MAX_HEALTH);
        if (attribute == null) return;

        double currentMaxHealth = attribute.getBaseValue();
        LifestealServerConfig config = LifestealServerConfig.getInstance();

        // Enhanced deathban sequence logic
        if (config.isDeathbanSequenceEnabled() && currentMaxHealth <= HEART_VALUE) {
            MinecraftServer server = player.getEntityWorld().getServer();
            if (server != null) {
                int steps = config.getDeathbanSequenceStepCount();
                int delaySeconds = config.getDeathbanSequenceStepDelaySeconds();

                for (int i = 0; i < steps; i++) {
                    int step = i + 1;
                    final int currentStep = step;
                    // Schedule the task to run after the specified delay
                    java.util.concurrent.CompletableFuture.runAsync(() -> {
                        try {
                            Thread.sleep(delaySeconds * 1000L * step); // Convert seconds to milliseconds
                            server.execute(() -> {
                                if (player != null && !player.isDisconnected()) {
                                    player.sendMessage(Text.literal("§cDeathban sequence step " + currentStep + "/" + steps), false);
                                    if (currentStep == steps) {
                                        if (config.isDeathBanTypeSpectator()) {
                                            playersToSpectate.put(player.getUuid(), true);
                                        } else {
                                            banPlayer(player);
                                        }
                                    }
                                }
                            });
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    });
                }
            } else {
                LifestealFabric.LOGGER.error("Server is null, cannot execute deathban sequence");
                // Fallback to immediate action if server is null
                if (config.isDeathBanTypeSpectator()) {
                    playersToSpectate.put(player.getUuid(), true);
                } else {
                    banPlayer(player);
                }
            }
        } else if (currentMaxHealth <= HEART_VALUE) {
            if (config.isDeathBanTypeSpectator()) {
                playersToSpectate.put(player.getUuid(), true);
            } else {
                banPlayer(player);
            }
        } else {
            playersToReduceHealth.put(player.getUuid(), true);
        }
    }


    // Ban the player if they die with 1 heart
    private static void banPlayer(ServerPlayerEntity player) {
        MinecraftServer server = player.getEntityWorld().getServer();

        if (server != null) {
            String banMessage = LifestealServerConfig.getInstance().getRandomDeathbanMessage();
            BannedPlayerEntry banEntry = new BannedPlayerEntry(
                    player.getPlayerConfigEntry(),
                    new Date(),
                    "Server",
                    null,
                    banMessage
            );

            server.getPlayerManager().getUserBanList().add(banEntry);
            player.networkHandler.disconnect(Text.literal(banMessage));

            // Reset hearts for when they return
            player.getAttributeInstance(EntityAttributes.MAX_HEALTH).setBaseValue(DEFAULT_HEARTS);
        }
    }
    
    /**
     * Checks if the attacker's weapon has the LifeSteal enchantment
     */
    private static boolean hasLifeStealEnchantment(ServerPlayerEntity attacker) {
        // Check the main hand weapon for LifeSteal enchantment
        ItemStack weaponStack = attacker.getMainHandStack();
        if (weaponStack.isEmpty()) return false;
        
        // Check if the item has the LifeSteal enchantment
        var enchantments = weaponStack.getEnchantments();
        for (var enchantmentEntry : enchantments.getEnchantments()) {
            var enchantmentKey = enchantmentEntry.getKey();
            if (enchantmentKey.isPresent() &&
                enchantmentKey.get().getValue().toString().equals("lifesteal-fabric:lifesteal")) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Gives a heart reward to the attacker
     */
    private static void giveHeartReward(ServerPlayerEntity attacker) {
        // Check if heart items are enabled before giving them
        if (LifestealServerConfig.getInstance().isHeartItemEnabled() && ModItems.HEART != null) {
            // When kill rewards are enabled, give hearts as normal
            if (attacker.getAttributeInstance(EntityAttributes.MAX_HEALTH).getValue() >= MAX_HEALTH_FOR_ITEM_DROP){
                ItemStack item = new ItemStack(ModItems.HEART, 1);
                attacker.giveItemStack(item);
            } else {
                attacker.getAttributeInstance(EntityAttributes.MAX_HEALTH).setBaseValue(attacker.getAttributeInstance(EntityAttributes.MAX_HEALTH).getBaseValue() + HEART_VALUE);
            }
        } else {
            // Give health directly instead of items if heart items are disabled
            attacker.getAttributeInstance(EntityAttributes.MAX_HEALTH).setBaseValue(attacker.getAttributeInstance(EntityAttributes.MAX_HEALTH).getBaseValue() + HEART_VALUE);
        }
    }
    
    /**
     * Checks if the attacker has the LifeSteal enchantment and applies its effect
     */
    private static void checkLifeStealEnchantment(ServerPlayerEntity attacker, ServerPlayerEntity killedPlayer) {
        // Check if LifeSteal enchantment is enabled in config
        if (!LifestealServerConfig.getInstance().isLifeStealEnchantmentEnabled()) {
            return;
        }
        
        // Check the main hand weapon for LifeSteal enchantment
        ItemStack weaponStack = attacker.getMainHandStack();
        if (weaponStack.isEmpty()) return;
        
        // Check if the item has the LifeSteal enchantment
        int enchantmentLevel = 0;
        var enchantments = weaponStack.getEnchantments();
        for (var enchantmentEntry : enchantments.getEnchantments()) {
            var enchantmentKey = enchantmentEntry.getKey();
            if (enchantmentKey.isPresent() &&
                enchantmentKey.get().getValue().toString().equals("lifesteal-fabric:lifesteal")) {
                enchantmentLevel = enchantments.getLevel(enchantmentEntry);
                break;
            }
        }
        if (enchantmentLevel <= 0) return;
        
        // Calculate chance based on enchantment level
        int chance = enchantmentLevel * 10; // Level I: 10%, Level II: 20%, Level III: 30%
        
        if (attacker.getEntityWorld().random.nextInt(100) < chance) {
            LifestealFabric.LOGGER.info("LifeSteal enchantment triggered! Level: " + enchantmentLevel);
            
            // Check if heart items are enabled
            if (LifestealServerConfig.getInstance().isHeartItemEnabled() && ModItems.HEART != null) {
                LifestealFabric.LOGGER.info("[DEBUG] LifeSteal enchantment giving heart item");
                // Apply the extra heart bonus
                if (attacker.getAttributeInstance(EntityAttributes.MAX_HEALTH).getValue() >= MAX_HEALTH_FOR_ITEM_DROP) {
                    // Drop heart item if at max health
                    ItemStack item = new ItemStack(ModItems.HEART, 1);
                    attacker.giveItemStack(item);
                    attacker.sendMessage(
                        Text.literal("§aYou stole an extra heart from " + killedPlayer.getName().getString() + "!"),
                        true
                    );
                } else {
                    // Increase health directly
                    attacker.getAttributeInstance(EntityAttributes.MAX_HEALTH).setBaseValue(
                        attacker.getAttributeInstance(EntityAttributes.MAX_HEALTH).getBaseValue() + HEART_VALUE
                    );
                    attacker.sendMessage(
                        Text.literal("§aYou stole an extra heart from " + killedPlayer.getName().getString() + "!"),
                        true
                    );
                }
            } else {
                LifestealFabric.LOGGER.info("[DEBUG] LifeSteal enchantment giving health directly - heart items disabled or not registered");
                // Always increase health directly if heart items are disabled
                attacker.getAttributeInstance(EntityAttributes.MAX_HEALTH).setBaseValue(
                    attacker.getAttributeInstance(EntityAttributes.MAX_HEALTH).getBaseValue() + HEART_VALUE
                );
                attacker.sendMessage(
                    Text.literal("§aYou stole an extra heart from " + killedPlayer.getName().getString() + "!"),
                    true
                );
            }
        }
    }
}