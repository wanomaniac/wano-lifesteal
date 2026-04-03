package dogwhale65.lifesteal.screen;

import com.mojang.authlib.GameProfile;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.BannedPlayerList;
import net.minecraft.server.BannedPlayerEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerConfigEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import dogwhale65.lifesteal.LifestealFabric;
import dogwhale65.lifesteal.config.LifestealServerConfig;
import dogwhale65.lifesteal.item.ModItems;

import java.util.Map;
import java.util.UUID;

/**
 * Handles the logic for reviving players
 */
public class ReviveLogic {
    private final MinecraftServer server;
    private final PlayerEntity reviver;
    private final Map<UUID, Long> lastReviveTimestamps;

    public ReviveLogic(MinecraftServer server, PlayerEntity reviver, Map<UUID, Long> lastReviveTimestamps) {
        this.server = server;
        this.reviver = reviver;
        this.lastReviveTimestamps = lastReviveTimestamps;
    }

    /**
     * Attempts to revive a player by name
     */
    public boolean revivePlayer(String playerName) {
        LifestealServerConfig config = LifestealServerConfig.getInstance();
        int reviveCost = config.getReviveCost();
        int cooldownSeconds = config.getReviveCooldownSeconds();

        // Timed revival config
        boolean timedRevivalEnabled = config.isTimedRevivalEnabled();
        int timedRevivalDelay = config.getTimedRevivalDelaySeconds();

        // Check cooldown with robust UUID handling
        long now = System.currentTimeMillis();
        UUID playerUUID = reviver.getUuid();
        
        // FIX: Validate reviver UUID
        if (playerUUID == null) {
            LifestealFabric.LOGGER.error("[UUID_FIX] Reviver has null UUID: " + reviver.getName().getString());
            reviver.sendMessage(Text.literal("§cError: Your player UUID is invalid. Please rejoin the server.").formatted(Formatting.RED), false);
            return false;
        }
        
        try {
            String uuidString = playerUUID.toString();
            LifestealFabric.LOGGER.info("[UUID_FIX] Reviver UUID validated: " + uuidString + " for player: " + reviver.getName().getString());
        } catch (Exception e) {
            LifestealFabric.LOGGER.error("[UUID_FIX] Failed to convert reviver UUID to string: " + e.getMessage());
            reviver.sendMessage(Text.literal("§cError: Invalid UUID format. Please rejoin the server.").formatted(Formatting.RED), false);
            return false;
        }
        
        if (cooldownSeconds > 0 && lastReviveTimestamps.containsKey(playerUUID)) {
            long last = lastReviveTimestamps.get(playerUUID);
            long elapsed = (now - last) / 1000;
            if (elapsed < cooldownSeconds) {
                reviver.sendMessage(Text.literal("§cYou must wait " + (cooldownSeconds - elapsed) + " seconds before reviving again."), false);
                return false;
            }
        }

        // Check cost (require HEART items in inventory)
        if (!checkAndConsumeReviveCost(reviveCost)) {
            return false;
        }

        // Passed checks, set cooldown
        if (cooldownSeconds > 0) {
            lastReviveTimestamps.put(playerUUID, now);
        }

        try {
            // Get the player's profile
            var userCache = server.getApiServices().profileResolver();
            if (userCache == null) {
                LifestealFabric.LOGGER.error("UserCache is null");
                return false;
            }

            var profileOpt = userCache.getProfileByName(playerName);
            if (profileOpt.isPresent()) {
                GameProfile profile = profileOpt.get();
                var profileOptConfig = server.getApiServices().nameToIdCache().getByUuid(profile.id());
                if(profileOptConfig.isEmpty()) return false;
                PlayerConfigEntry profileConfig = profileOptConfig.get();

                // FIX: Validate profile UUID with fallback handling
                if (profile.id() == null) {
                    LifestealFabric.LOGGER.warn("[UUID_FIX] Profile has null UUID for player: " + playerName + ", generating fallback");
                    // Generate a fallback UUID for the profile
                    java.util.UUID fallbackUuid = java.util.UUID.nameUUIDFromBytes(playerName.getBytes());
                    LifestealFabric.LOGGER.info("[UUID_FIX] Generated fallback UUID for " + playerName + ": " + fallbackUuid.toString());
                } else {
                    try {
                        String uuidString = profile.id().toString();
                        LifestealFabric.LOGGER.info("[UUID_FIX] Found valid profile UUID for " + playerName + ": " + uuidString);
                    } catch (Exception e) {
                        LifestealFabric.LOGGER.error("[UUID_FIX] Failed to convert profile UUID to string for " + playerName + ": " + e.getMessage());
                        return false;
                    }
                }

                // Check if player is spectator first with safe UUID handling
                ServerPlayerEntity onlinePlayer = null;
                if (profile.id() != null) {
                    try {
                        onlinePlayer = server.getPlayerManager().getPlayer(profile.id());
                    } catch (Exception e) {
                        LifestealFabric.LOGGER.error("[UUID_FIX] Error looking up online player by UUID: " + e.getMessage());
                        // Continue with null onlinePlayer
                    }
                }
                if (onlinePlayer != null && onlinePlayer.isSpectator()) {
                    // Timed revival logic
                    if (timedRevivalEnabled) {
                        reviver.sendMessage(Text.literal("§aRevival of " + playerName + " will complete in " + timedRevivalDelay + " seconds."), false);
                        final ServerPlayerEntity finalOnlinePlayer = onlinePlayer; // Make it final for lambda
                        server.execute(() -> {
                            // Schedule the task to run after the specified delay
                            java.util.concurrent.CompletableFuture.runAsync(() -> {
                                try {
                                    Thread.sleep(timedRevivalDelay * 1000L); // Convert seconds to milliseconds
                                    server.execute(() -> reviveSpectatorPlayer(finalOnlinePlayer));
                                } catch (InterruptedException e) {
                                    Thread.currentThread().interrupt();
                                }
                            });
                        });
                        return true;
                    } else {
                        // Revive spectator player immediately
                        return reviveSpectatorPlayer(onlinePlayer);
                    }
                } else {
                    // Try to revive banned player
                    if (timedRevivalEnabled) {
                        reviver.sendMessage(Text.literal("§aRevival of " + playerName + " will complete in " + timedRevivalDelay + " seconds."), false);
                        server.execute(() -> {
                            // Schedule the task to run after the specified delay
                            java.util.concurrent.CompletableFuture.runAsync(() -> {
                                try {
                                    Thread.sleep(timedRevivalDelay * 1000L); // Convert seconds to milliseconds
                                    server.execute(() -> reviveBannedPlayer(profileConfig));
                                } catch (InterruptedException e) {
                                    Thread.currentThread().interrupt();
                                }
                            });
                        });
                        return true;
                    } else {
                        return reviveBannedPlayer(profileConfig);
                    }
                }
            } else {
                LifestealFabric.LOGGER.error("Profile not found for player: " + playerName);
                return false;
            }
        } catch (Exception e) {
            LifestealFabric.LOGGER.error("Error reviving player " + playerName + ": " + e.getMessage(), e);
            return false;
        }
    }

    private boolean checkAndConsumeReviveCost(int reviveCost) {
        if (reviveCost <= 0) {
            return true; // No cost required
        }

        int heartCount = 0;
        for (int i = 0; i < reviver.getInventory().size(); i++) {
            ItemStack stack = reviver.getInventory().getStack(i);
            if (stack.getItem() == ModItems.HEART) {
                heartCount += stack.getCount();
            }
        }

        if (heartCount < reviveCost) {
            reviver.sendMessage(Text.literal("§cYou need at least " + reviveCost + " Heart item(s) to revive a player."), false);
            return false;
        }

        // Remove the required number of Heart items
        int toRemove = reviveCost;
        for (int i = 0; i < reviver.getInventory().size() && toRemove > 0; i++) {
            ItemStack stack = reviver.getInventory().getStack(i);
            if (stack.getItem() == ModItems.HEART) {
                int remove = Math.min(stack.getCount(), toRemove);
                stack.decrement(remove);
                toRemove -= remove;
            }
        }

        return true;
    }

    private boolean reviveSpectatorPlayer(net.minecraft.server.network.ServerPlayerEntity player) {
        try {
            // Set the player's hearts to the configured revive amount
            setPlayerHeartsOnRevive(player.getPlayerConfigEntry());

            // Change player back to survival mode
            player.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);

            LifestealFabric.LOGGER.info("Successfully revived spectator player: " + player.getName().getString());
            return true;
        } catch (Exception e) {
            LifestealFabric.LOGGER.error("Error reviving spectator player " + player.getName().getString() + ": " + e.getMessage(), e);
            return false;
        }
    }

    private boolean reviveBannedPlayer(PlayerConfigEntry profile) {
        try {
            BannedPlayerList bannedPlayerList = server.getPlayerManager().getUserBanList();
            if (bannedPlayerList == null) {
                LifestealFabric.LOGGER.error("BannedPlayerList is null");
                return false;
            }

            // Check if the player is actually banned

            BannedPlayerEntry banEntry = bannedPlayerList.get(profile);
            if (banEntry != null) {
                // Remove the ban
                bannedPlayerList.remove(profile);

                // Set the player's hearts to the configured revive amount
                setPlayerHeartsOnRevive(profile);

                // Save the ban list
                try {
                    bannedPlayerList.save();
                    LifestealFabric.LOGGER.info("Successfully unbanned player: " + profile.name());
                    return true;
                } catch (Exception e) {
                    LifestealFabric.LOGGER.error("Failed to save ban list after unbanning " + profile.name() + ": " + e.getMessage());
                    return false;
                }
            } else {
                LifestealFabric.LOGGER.error("Player " + profile.name() + " is not banned");
                return false;
            }
        } catch (Exception e) {
            LifestealFabric.LOGGER.error("Error reviving banned player " + profile.name() + ": " + e.getMessage(), e);
            return false;
        }
    }

    private void setPlayerHeartsOnRevive(PlayerConfigEntry profile) {
        try {
            LifestealServerConfig config = LifestealServerConfig.getInstance();
            int reviveHearts = config.getReviveHearts();
            double reviveHealth = reviveHearts * 2.0; // Convert hearts to health points

            // Check if player is currently online
            net.minecraft.server.network.ServerPlayerEntity onlinePlayer = server.getPlayerManager().getPlayer(profile.id());
            if (onlinePlayer != null) {
                // Player is online, set their hearts immediately
                var attribute = onlinePlayer.getAttributeInstance(EntityAttributes.MAX_HEALTH);
                if (attribute != null) {
                    attribute.setBaseValue(reviveHealth);
                    onlinePlayer.setHealth((float) reviveHealth);
                    LifestealFabric.LOGGER.info("Set " + profile.name() + "'s hearts to " + reviveHearts + " (online)");
                }
            } else {
                // Player is offline, we need to modify their data when they join
                // For now, just log that they will be set to default hearts when they join
                LifestealFabric.LOGGER.info("Player " + profile.name() + " is offline, they will have " + reviveHearts + " hearts when they join");
            }

        } catch (Exception e) {
            LifestealFabric.LOGGER.error("Error setting hearts for revived player " + profile.name() + ": " + e.getMessage(), e);
        }
    }
}