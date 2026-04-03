package dogwhale65.lifesteal.screen;

import net.minecraft.command.DefaultPermissions;
import net.minecraft.command.permission.LeveledPermissionPredicate;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.util.Formatting;
import net.minecraft.screen.slot.SlotActionType;

import dogwhale65.lifesteal.LifestealFabric;

// Custom read-only slot that prevents item taking
class ReadOnlySlot extends Slot {
    public ReadOnlySlot(Inventory inventory, int index, int x, int y) {
        super(inventory, index, x, y);
    }
    
    @Override
    public boolean canTakeItems(PlayerEntity playerEntity) {
        return false; // Prevent taking items
    }
    
    @Override
    public boolean canInsert(ItemStack stack) {
        return false; // Prevent inserting items
    }
}

public class ReviveScreenHandler extends ScreenHandler {
    // Track last revive time per player (by UUID)
    private static final java.util.Map<java.util.UUID, Long> lastReviveTimestamps = new java.util.HashMap<>();

    private final Inventory inventory;
    private final PlayerEntity player;
    @SuppressWarnings("unused")
    private final MinecraftServer server;

    // New separated components
    private final PlayerCollector playerCollector;
    private final PageManager pageManager;
    private final ReviveItemFactory itemFactory;
    private final ReviveLogic reviveLogic;
    private final ConfirmationDialog confirmationDialog;
    private final LifeBeaconManager lifeBeaconManager;

    private String pendingRevivePlayer = null; // For confirmation dialog

    public ReviveScreenHandler(int syncId, PlayerInventory playerInventory, MinecraftServer server) {
        super(ScreenHandlerType.GENERIC_9X3, syncId);
        this.player = playerInventory.player;
        this.server = server;
        this.inventory = new SimpleInventory(9 * 3);

        // Initialize new components
        this.playerCollector = new PlayerCollector(server);
        this.pageManager = new PageManager();
        this.itemFactory = new ReviveItemFactory();
        this.reviveLogic = new ReviveLogic(server, player, lastReviveTimestamps);
        
        // FIX: Validate player UUID on screen handler creation
        if (player.getUuid() == null) {
            LifestealFabric.LOGGER.error("[UUID_FIX] Player has null UUID when creating ReviveScreenHandler: " + player.getName().getString());
        } else {
            try {
                String uuidString = player.getUuid().toString();
                LifestealFabric.LOGGER.info("[UUID_FIX] ReviveScreenHandler created for player: " + player.getName().getString() + " with UUID: " + uuidString);
            } catch (Exception e) {
                LifestealFabric.LOGGER.error("[UUID_FIX] Failed to convert player UUID to string in ReviveScreenHandler: " + e.getMessage());
            }
        }
        this.confirmationDialog = new ConfirmationDialog(inventory, itemFactory);
        this.lifeBeaconManager = new LifeBeaconManager();

        // Add slots for the inventory - make them non-interactive
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new ReadOnlySlot(inventory, col + row * 9, 8 + col * 18, 18 + row * 18));
            }
        }

        // Add player inventory slots
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }

        // Add player hotbar slots
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }

        populateWithBannedPlayers();
    }

    private void populateWithBannedPlayers() {
        // First, collect all banned players and spectator players
        playerCollector.collectPlayers();

        // Then populate the current page
        populateCurrentPage();
    }
    
    
    
    private void populateCurrentPage() {
        pageManager.populateCurrentPage(inventory, playerCollector.getBannedPlayers(),
                                      playerCollector.getSpectatorPlayers(), itemFactory);
    }
    
    
    

    @Override
    public boolean canUse(PlayerEntity player) {
        // Operators (permission level 2) can use the revive menu without a Life Beacon
        if (player.getPermissions().hasPermission(DefaultPermissions.ADMINS)) {
            return this.inventory.canPlayerUse(player);
        }
        
        // Check if player still has a Life Beacon in their inventory
        if (!lifeBeaconManager.hasLifeBeaconInInventory(player)) {
            return false; // This will close the screen
        }
        return this.inventory.canPlayerUse(player);
    }
    

    @Override
    public ItemStack quickMove(PlayerEntity player, int slot) {
        // Prevent all shift-clicking and item transfers
        return ItemStack.EMPTY;
    }
    
    @Override
    public boolean canInsertIntoSlot(ItemStack stack, Slot slot) {
        // Prevent any items from being inserted into slots
        return false;
    }
    
    @Override
    public boolean canInsertIntoSlot(Slot slot) {
        // Prevent any items from being inserted into slots
        return false;
    }
    
    @Override
    public boolean onButtonClick(PlayerEntity player, int id) {
        // Prevent button interactions except our custom ones
        return false;
    }
    
    @Override
    public void onSlotClick(int slotIndex, int button, SlotActionType actionType, PlayerEntity player) {
        LifestealFabric.LOGGER.debug("Slot clicked: index={}, actionType={}", slotIndex, actionType);
        // Check if the clicked slot is in our revive inventory (slots 0-26)
        if (slotIndex >= 0 && slotIndex < 27 && actionType == SlotActionType.PICKUP) {
            Slot clickedSlot = this.slots.get(slotIndex);
            if (clickedSlot != null && clickedSlot.hasStack()) {
                ItemStack clickedStack = clickedSlot.getStack();
                
                if (clickedStack.contains(DataComponentTypes.CUSTOM_NAME)) {
                    Text customName = clickedStack.get(DataComponentTypes.CUSTOM_NAME);
                    String nameText = customName.getString();
                    
                    // Handle navigation buttons
                    if (nameText.equals("Previous Page")) {
                        if (pageManager.navigateToPreviousPage()) {
                            populateCurrentPage();
                        }
                        return;
                    } else if (nameText.equals("Next Page")) {
                        if (pageManager.navigateToNextPage(playerCollector.getTotalRevivableCount())) {
                            populateCurrentPage();
                        }
                        return;
                    } else if (nameText.startsWith("Page ")) {
                        // Clicking on page info does nothing
                        return;
                    }
                    
                    // Handle revive items
                    if (nameText.startsWith("Revive ")) {
                        String playerName = nameText.substring(7); // Remove "Revive " prefix
                        
                        if (pendingRevivePlayer == null) {
                            // Show confirmation dialog
                            pendingRevivePlayer = playerName;
                            confirmationDialog.showConfirmationDialog(playerName, playerCollector.getBannedPlayers(), playerCollector.getSpectatorPlayers());
                            LifestealFabric.LOGGER.info("Showing confirmation dialog for: " + playerName);
                        }
                        return;
                    }
                    
                    // Handle confirmation dialog buttons
                    if (nameText.equals("✓ YES - Revive Player")) {
                        if (pendingRevivePlayer != null) {
                            String playerName = pendingRevivePlayer;
                            pendingRevivePlayer = null;
                            
                            LifestealFabric.LOGGER.info("Confirmed revive for: " + playerName);
                            
                            // Try to revive the player
                            if (reviveLogic.revivePlayer(playerName)) {
                                player.sendMessage(Text.literal("Successfully revived " + playerName + "!").formatted(Formatting.GREEN), false);

                                // Remove the Life Beacon from the player's inventory (only if they have one and are not an operator)
                                if (!player.getPermissions().hasPermission(DefaultPermissions.ADMINS) && lifeBeaconManager.hasLifeBeaconInInventory(player)) {
                                    lifeBeaconManager.removeLifeBeaconFromInventory(player);
                                    LifestealFabric.LOGGER.info("Life Beacon removed from player inventory after revival.");
                                } else if (player.getPermissions().hasPermission(DefaultPermissions.ADMINS)) {
                                    LifestealFabric.LOGGER.info("Operator revived " + playerName + " without consuming a Life Beacon.");
                                }

                                // Close the screen by setting a flag or using server player
                                if (player instanceof net.minecraft.server.network.ServerPlayerEntity) {
                                    ((net.minecraft.server.network.ServerPlayerEntity) player).closeHandledScreen();
                                }

                                LifestealFabric.LOGGER.info("Player " + playerName + " has been revived! Screen closed.");
                            } else {
                                player.sendMessage(Text.literal("Failed to revive " + playerName + ". Please try again.").formatted(Formatting.RED), false);
                                populateCurrentPage(); // Refresh page
                            }
                        }
                        return;
                    } else if (nameText.equals("✗ NO - Cancel")) {
                        if (pendingRevivePlayer != null) {
                            LifestealFabric.LOGGER.info("Cancelled revive for: " + pendingRevivePlayer);
                            pendingRevivePlayer = null;
                            populateCurrentPage(); // Refresh page
                        }
                        return;
                    }
                }
            }
        }
        super.onSlotClick(slotIndex, button, actionType, player);
    }
    
}
