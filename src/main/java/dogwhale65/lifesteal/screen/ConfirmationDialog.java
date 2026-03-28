package dogwhale65.lifesteal.screen;

import com.mojang.authlib.GameProfile;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import dogwhale65.lifesteal.LifestealFabric;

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
    public void showConfirmationDialog(String playerName, List<GameProfile> bannedPlayers, List<GameProfile> spectatorPlayers) {
        // Clear the inventory
        for (int i = 0; i < inventory.size(); i++) {
            inventory.setStack(i, ItemStack.EMPTY);
        }

        // Find the player's profile
        GameProfile playerProfile = findPlayerProfile(playerName, bannedPlayers, spectatorPlayers);
        boolean isSpectator = spectatorPlayers.contains(playerProfile);

        if (playerProfile != null) {
            // Create confirmation item
            ItemStack confirmationItem = itemFactory.createConfirmationItem(playerProfile, isSpectator);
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

    private GameProfile findPlayerProfile(String playerName, List<GameProfile> bannedPlayers, List<GameProfile> spectatorPlayers) {
        // Check banned players first
        for (GameProfile profile : bannedPlayers) {
            if (profile.getName().equals(playerName)) {
                return profile;
            }
        }

        // Check spectator players
        for (GameProfile profile : spectatorPlayers) {
            if (profile.getName().equals(playerName)) {
                return profile;
            }
        }

        return null;
    }
}