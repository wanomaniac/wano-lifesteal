package dogwhale65.lifesteal.screen;

import com.mojang.authlib.GameProfile;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import dogwhale65.lifesteal.LifestealFabric;
import net.minecraft.server.PlayerConfigEntry;

import java.util.List;

/**
 * Handles confirmation dialogs for revive operations
 */
public class ConfirmationDialog {
    private final Inventory inventory;
    private final ReviveItemFactory itemFactory;

    public ConfirmationDialog(Inventory inventory, ReviveItemFactory itemFactory) {
        this.inventory = inventory;
        this.itemFactory = itemFactory;
    }

    /**
     * Shows a confirmation dialog for reviving a player
     */
    public void showConfirmationDialog(String playerName, List<PlayerConfigEntry> bannedPlayers, List<PlayerConfigEntry> spectatorPlayers) {
        // Clear the inventory
        for (int i = 0; i < inventory.size(); i++) {
            inventory.setStack(i, ItemStack.EMPTY);
        }

        // Find the player's profile
        PlayerConfigEntry playerProfile = findPlayerProfile(playerName, bannedPlayers, spectatorPlayers);
        boolean isSpectator = spectatorPlayers.contains(playerProfile);
        if (playerProfile != null) {
            // Create confirmation item
            if(LifestealFabric.CURRENT_SERVER == null) return;
            var profileOpt = LifestealFabric.CURRENT_SERVER.getApiServices().profileResolver().getProfileById(playerProfile.id());
            if(profileOpt.isEmpty()) return;
            var gProfile = profileOpt.get();
            ItemStack confirmationItem = itemFactory.createConfirmationItem(gProfile, isSpectator);
            inventory.setStack(13, confirmationItem); // Place the confirmation item in the center

            // Create YES button
            ItemStack yesButton = itemFactory.createYesButton(playerName, isSpectator);
            inventory.setStack(11, yesButton);

            // Create NO button
            ItemStack noButton = itemFactory.createNoButton();
            inventory.setStack(15, noButton);

            LifestealFabric.LOGGER.info("Showing confirmation dialog for: " + playerName);
        }
    }

    private PlayerConfigEntry findPlayerProfile(String playerName, List<PlayerConfigEntry> bannedPlayers, List<PlayerConfigEntry> spectatorPlayers) {
        // Check banned players first
        for (PlayerConfigEntry profile : bannedPlayers) {
            if (profile.name().equals(playerName)) {
                return profile;
            }
        }

        // Check spectator players
        for (PlayerConfigEntry profile : spectatorPlayers) {
            if (profile.name().equals(playerName)) {
                return profile;
            }
        }

        return null;
    }
}