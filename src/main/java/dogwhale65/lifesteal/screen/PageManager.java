package dogwhale65.lifesteal.screen;

import com.mojang.authlib.GameProfile;
import dogwhale65.lifesteal.LifestealFabricClient;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerConfigEntry;
import net.minecraft.text.Text;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.util.Formatting;
import dogwhale65.lifesteal.LifestealFabric;

import java.util.List;

/**
 * Handles pagination logic for the revive screen
 */
public class PageManager {
    private static final int ITEMS_PER_PAGE = 18; // 3 rows of 7 items, leaving space for navigation
    private int currentPage = 0;

    /**
     * Populates the current page with player items
     */
    public void populateCurrentPage(Inventory inventory, List<PlayerConfigEntry> bannedPlayers,
                                   List<PlayerConfigEntry> spectatorPlayers, ReviveItemFactory itemFactory) {
        // Clear the inventory
        for (int i = 0; i < inventory.size(); i++) {
            inventory.setStack(i, ItemStack.EMPTY);
        }

        // Combine banned and spectator players
        List<PlayerConfigEntry> allRevivablePlayers = getAllRevivablePlayers(bannedPlayers, spectatorPlayers);

        // Calculate page bounds
        int startIndex = currentPage * ITEMS_PER_PAGE;
        int endIndex = Math.min(startIndex + ITEMS_PER_PAGE, allRevivablePlayers.size());

        // Add players for current page
        for (int i = startIndex; i < endIndex; i++) {
            PlayerConfigEntry profile = allRevivablePlayers.get(i);
            boolean isSpectator = spectatorPlayers.contains(profile);
            if(LifestealFabric.CURRENT_SERVER == null) return;
            var profileOpt = LifestealFabric.CURRENT_SERVER.getApiServices().profileResolver().getProfileById(profile.id());
            if(profileOpt.isEmpty()) return;
            var gProfile = profileOpt.get();
            ItemStack reviveItem = itemFactory.createReviveItem(gProfile, isSpectator);
            inventory.setStack(i - startIndex, reviveItem);
        }

        // Add navigation buttons
        addNavigationButtons(inventory, bannedPlayers.size(), spectatorPlayers.size());

        LifestealFabric.LOGGER.info("Populated page " + (currentPage + 1) + " with " + (endIndex - startIndex) + " items");
    }

    private List<PlayerConfigEntry> getAllRevivablePlayers(List<PlayerConfigEntry> bannedPlayers, List<PlayerConfigEntry> spectatorPlayers) {
        List<PlayerConfigEntry> allPlayers = new java.util.ArrayList<>();
        allPlayers.addAll(bannedPlayers);
        allPlayers.addAll(spectatorPlayers);
        return allPlayers;
    }

    private void addNavigationButtons(Inventory inventory, int bannedCount, int spectatorCount) {
        int totalRevivableCount = bannedCount + spectatorCount;
        int totalPages = Math.max(1, (int) Math.ceil((double) totalRevivableCount / ITEMS_PER_PAGE));

        // Handle empty case
        if (totalRevivableCount == 0) {
            // Show "No players to revive" message
            ItemStack noPlayersInfo = new ItemStack(Items.BARRIER);
            noPlayersInfo.set(DataComponentTypes.CUSTOM_NAME,
                Text.literal("No Players to Revive").formatted(Formatting.RED, Formatting.BOLD));

            List<Text> lore = new java.util.ArrayList<>();
            lore.add(Text.literal("No players are currently banned").formatted(Formatting.GRAY));
            lore.add(Text.literal("with the 'run out of hearts' reason").formatted(Formatting.GRAY));
            noPlayersInfo.set(DataComponentTypes.LORE, new LoreComponent(lore));

            inventory.setStack(22, noPlayersInfo); // Bottom center
            return;
        }

        // Previous page button (bottom left)
        if (currentPage > 0) {
            ItemStack prevButton = new ItemStack(Items.ARROW);
            prevButton.set(DataComponentTypes.CUSTOM_NAME,
                Text.literal("Previous Page").formatted(Formatting.YELLOW, Formatting.BOLD));

            List<Text> lore = new java.util.ArrayList<>();
            lore.add(Text.literal("Page " + currentPage + " of " + totalPages).formatted(Formatting.GRAY));
            lore.add(Text.literal("Click to go to previous page").formatted(Formatting.GREEN));
            prevButton.set(DataComponentTypes.LORE, new LoreComponent(lore));

            inventory.setStack(18, prevButton); // Bottom left corner
        }

        // Next page button (bottom right)
        if (currentPage < totalPages - 1) {
            ItemStack nextButton = new ItemStack(Items.ARROW);
            nextButton.set(DataComponentTypes.CUSTOM_NAME,
                Text.literal("Next Page").formatted(Formatting.YELLOW, Formatting.BOLD));

            List<Text> lore = new java.util.ArrayList<>();
            lore.add(Text.literal("Page " + (currentPage + 2) + " of " + totalPages).formatted(Formatting.GRAY));
            lore.add(Text.literal("Click to go to next page").formatted(Formatting.GREEN));
            nextButton.set(DataComponentTypes.LORE, new LoreComponent(lore));

            inventory.setStack(26, nextButton); // Bottom right corner
        }

        // Page info (bottom center)
        ItemStack pageInfo = new ItemStack(Items.BOOK);
        pageInfo.set(DataComponentTypes.CUSTOM_NAME,
            Text.literal("Page " + (currentPage + 1) + " of " + totalPages).formatted(Formatting.AQUA, Formatting.BOLD));

        List<Text> lore = new java.util.ArrayList<>();
        lore.add(Text.literal("Total banned players: " + bannedCount).formatted(Formatting.GRAY));
        lore.add(Text.literal("Total spectator players: " + spectatorCount).formatted(Formatting.GRAY));
        lore.add(Text.literal("Players on this page: " + Math.min(ITEMS_PER_PAGE, totalRevivableCount - currentPage * ITEMS_PER_PAGE)).formatted(Formatting.GRAY));
        pageInfo.set(DataComponentTypes.LORE, new LoreComponent(lore));

        inventory.setStack(22, pageInfo); // Bottom center
    }

    public boolean navigateToPreviousPage() {
        if (currentPage > 0) {
            currentPage--;
            LifestealFabric.LOGGER.info("Navigated to page " + (currentPage + 1));
            return true;
        }
        return false;
    }

    public boolean navigateToNextPage(int totalRevivableCount) {
        int totalPages = (int) Math.ceil((double) totalRevivableCount / ITEMS_PER_PAGE);
        if (currentPage < totalPages - 1) {
            currentPage++;
            LifestealFabric.LOGGER.info("Navigated to page " + (currentPage + 1));
            return true;
        }
        return false;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public void resetPage() {
        currentPage = 0;
    }
}