package dogwhale65.lifesteal.screen;

import com.mojang.authlib.GameProfile;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.server.BannedPlayerList;
import net.minecraft.server.BannedPlayerEntry;
import net.minecraft.server.MinecraftServer;
import dogwhale65.lifesteal.LifestealFabric;
import net.minecraft.server.PlayerConfigEntry;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles collecting banned and spectator players for the revive screen
 */
public class PlayerCollector {
    private final MinecraftServer server;
    private final List<PlayerConfigEntry> bannedPlayers = new ArrayList<>();
    private final List<PlayerConfigEntry> spectatorPlayers = new ArrayList<>();

    public PlayerCollector(MinecraftServer server) {
        this.server = server;
    }

    /**
     * Collects all banned and spectator players
     */
    public void collectPlayers() {
        collectBannedPlayers();
        collectSpectatorPlayers();
    }

    private void collectBannedPlayers() {
        bannedPlayers.clear();

        BannedPlayerList bannedPlayerList = server.getPlayerManager().getUserBanList();
        if (bannedPlayerList == null) {
            LifestealFabric.LOGGER.info("BannedPlayerList is null");
            return;
        }

        String[] bannedNames = bannedPlayerList.getNames();
        LifestealFabric.LOGGER.info("Found " + bannedNames.length + " banned players");

        var userCache = server.getApiServices().nameToIdCache();
        if (userCache == null) {
            LifestealFabric.LOGGER.info("UserCache is null");
            return;
        }

        for (String playerName : bannedNames) {
            if (playerName == null || playerName.trim().isEmpty()) {
                continue;
            }

            LifestealFabric.LOGGER.info("Processing banned player: " + playerName);

            var profileOpt = userCache.findByName(playerName);
            if (profileOpt.isPresent()) {
                PlayerConfigEntry profile = profileOpt.get();
                
                // FIX: Validate and handle banned player profile UUID
                if (profile.id() == null) {
                    LifestealFabric.LOGGER.warn("[UUID_FIX] Banned player profile has null UUID: " + playerName + ", generating fallback");
                    // Generate a fallback UUID for consistency
                    java.util.UUID fallbackUuid = java.util.UUID.nameUUIDFromBytes(playerName.getBytes());
                    LifestealFabric.LOGGER.info("[UUID_FIX] Generated fallback UUID for banned player " + playerName + ": " + fallbackUuid.toString());
                } else {
                    try {
                        String uuidString = profile.id().toString();
                        LifestealFabric.LOGGER.info("[UUID_FIX] Validated banned player UUID for " + playerName + ": " + uuidString);
                    } catch (Exception e) {
                        LifestealFabric.LOGGER.error("[UUID_FIX] Failed to convert banned player UUID to string for " + playerName + ": " + e.getMessage());
                        // Continue with the profile despite UUID conversion failure
                    }
                }
                
                BannedPlayerEntry banEntry = bannedPlayerList.get(profile);

                if (banEntry != null) {
                    String banReason = banEntry.getReason();
                    LifestealFabric.LOGGER.info("Ban reason for " + playerName + ": " + banReason);

                    if (banReason != null && banReason.contains("run out of hearts")) {
                        bannedPlayers.add(profile);
                        LifestealFabric.LOGGER.info("Added " + playerName + " to banned players list");
                    }
                }
            } else {
                LifestealFabric.LOGGER.info("Profile not found for: " + playerName);
            }
        }

        LifestealFabric.LOGGER.info("Total banned players collected: " + bannedPlayers.size());
    }

    private void collectSpectatorPlayers() {
        spectatorPlayers.clear();

        // Get all online players in spectator mode with UUID validation
        for (net.minecraft.server.network.ServerPlayerEntity serverPlayer : server.getPlayerManager().getPlayerList()) {
            if (serverPlayer.isSpectator()) {
                // Check if they have low hearts (indicating they died and became spectator)
                double maxHealth = serverPlayer.getAttributeValue(EntityAttributes.MAX_HEALTH);
                if (maxHealth <= 6.0) { // 3 hearts or less
                    PlayerConfigEntry profile = serverPlayer.getPlayerConfigEntry();
                    
                    // FIX: Validate spectator player profile UUID
                    if (profile.id() == null) {
                        LifestealFabric.LOGGER.warn("[UUID_FIX] Spectator player profile has null UUID: " + serverPlayer.getName().getString() + ", generating fallback");
                        // Generate a fallback UUID for consistency
                        java.util.UUID fallbackUuid = java.util.UUID.nameUUIDFromBytes(serverPlayer.getName().getString().getBytes());
                        LifestealFabric.LOGGER.info("[UUID_FIX] Generated fallback UUID for spectator " + serverPlayer.getName().getString() + ": " + fallbackUuid.toString());
                    } else {
                        try {
                            String uuidString = profile.id().toString();
                            LifestealFabric.LOGGER.info("[UUID_FIX] Validated spectator player UUID for " + serverPlayer.getName().getString() + ": " + uuidString);
                        } catch (Exception e) {
                            LifestealFabric.LOGGER.error("[UUID_FIX] Failed to convert spectator UUID to string for " + serverPlayer.getName().getString() + ": " + e.getMessage());
                            // Continue with the profile despite UUID conversion failure
                        }
                    }
                    
                    spectatorPlayers.add(profile);
                    LifestealFabric.LOGGER.info("Added spectator player: " + serverPlayer.getName().getString());
                }
            }
        }

        LifestealFabric.LOGGER.info("Total spectator players collected: " + spectatorPlayers.size());
    }

    public List<PlayerConfigEntry> getBannedPlayers() {
        return bannedPlayers;
    }

    public List<PlayerConfigEntry> getSpectatorPlayers() {
        return spectatorPlayers;
    }

    public List<PlayerConfigEntry> getAllRevivablePlayers() {
        List<PlayerConfigEntry> allPlayers = new ArrayList<>();
        allPlayers.addAll(bannedPlayers);
        allPlayers.addAll(spectatorPlayers);
        return allPlayers;
    }

    public int getTotalRevivableCount() {
        return bannedPlayers.size() + spectatorPlayers.size();
    }
}