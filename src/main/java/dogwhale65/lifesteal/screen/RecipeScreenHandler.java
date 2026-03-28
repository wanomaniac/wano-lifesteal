package dogwhale65.lifesteal.screen;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import dogwhale65.lifesteal.item.ModItems;
import dogwhale65.lifesteal.config.LifestealServerConfig;
import dogwhale65.lifesteal.LifestealFabric;

// Custom read-only slot that prevents item taking
class RecipeSlot extends Slot {
    public RecipeSlot(Inventory inventory, int index, int x, int y) {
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

public class RecipeScreenHandler extends ScreenHandler {
    private final Inventory inventory;
    private final PlayerEntity player;
    
    // Recipe types in order: Heart Fragment -> Heart Item -> Beacon of Life
    private static final int RECIPE_HEART_FRAGMENT = 0;
    private static final int RECIPE_HEART_ITEM = 1;
    private static final int RECIPE_BEACON_OF_LIFE = 2;
    
    private int currentRecipe = RECIPE_HEART_FRAGMENT;
    
    public RecipeScreenHandler(int syncId, PlayerInventory playerInventory) {
        super(ScreenHandlerType.GENERIC_9X3, syncId);
        this.player = playerInventory.player;
        this.inventory = new SimpleInventory(9 * 3);
        
        // Add slots for the recipe display - make them non-interactive
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new RecipeSlot(inventory, col + row * 9, 8 + col * 18, 18 + row * 18));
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
        
        // Display the first recipe (Heart Fragment)
        displayCurrentRecipe();
    }
    
    private void displayCurrentRecipe() {
        // Clear the inventory first
        inventory.clear();
        
        // Get config to check which items are enabled
        LifestealServerConfig config = LifestealServerConfig.getInstance();
        
        // Skip disabled recipes
        if (currentRecipe == RECIPE_HEART_FRAGMENT && (!config.isHeartFragmentsEnabled() || !config.isHeartCraftingEnabled())) {
            LifestealFabric.LOGGER.info("[DEBUG] Skipping Heart Fragment recipe - fragments or crafting disabled");
            if (currentRecipe < RECIPE_BEACON_OF_LIFE) {
                currentRecipe++;
                displayCurrentRecipe();
                return;
            }
        }
        
        if (currentRecipe == RECIPE_HEART_ITEM && (!config.isHeartItemEnabled() || !config.isHeartCraftingEnabled())) {
            LifestealFabric.LOGGER.info("[DEBUG] Skipping Heart Item recipe - heart item or crafting disabled");
            if (currentRecipe < RECIPE_BEACON_OF_LIFE) {
                currentRecipe++;
                displayCurrentRecipe();
                return;
            }
        }
        
        switch (currentRecipe) {
            case RECIPE_HEART_FRAGMENT:
                displayHeartFragmentRecipe();
                break;
            case RECIPE_HEART_ITEM:
                displayHeartItemRecipe();
                break;
            case RECIPE_BEACON_OF_LIFE:
                displayBeaconOfLifeRecipe();
                break;
        }
    }
    
    private void displayHeartFragmentRecipe() {
        // Recipe: Diamond blocks around a totem of undying
        // D D D
        // D T D
        // D D D
        
        // Title at top
        inventory.setStack(4, createTitleItem("Heart Fragment Recipe"));
        
        // Diamond blocks
        ItemStack diamondBlock = new ItemStack(Items.DIAMOND_BLOCK);
        setItemName(diamondBlock, "Diamond Block");
        
        inventory.setStack(0, diamondBlock);
        inventory.setStack(1, diamondBlock);
        inventory.setStack(2, diamondBlock);
        inventory.setStack(3, diamondBlock);
        inventory.setStack(5, diamondBlock);
        inventory.setStack(6, diamondBlock);
        inventory.setStack(7, diamondBlock);
        inventory.setStack(8, diamondBlock);
        
        // Totem of undying in center
        ItemStack totem = new ItemStack(Items.TOTEM_OF_UNDYING);
        setItemName(totem, "Totem of Undying");
        inventory.setStack(13, totem);
        
        // Result at bottom - only if heart fragments are enabled
        if (ModItems.HEART_FRAG != null) {
            ItemStack result = new ItemStack(ModItems.HEART_FRAG);
            setItemName(result, "Heart Fragment");
            inventory.setStack(22, result);
        } else {
            // Show a disabled indicator
            ItemStack disabled = new ItemStack(Items.BARRIER);
            setItemName(disabled, "Heart Fragments Disabled");
            inventory.setStack(22, disabled);
        }
        
        // Navigation arrows
        addNavigationArrows();
    }
    
    private void displayHeartItemRecipe() {
        // Recipe: Nether stars and heart fragments around an enchanted golden apple
        // N H N
        // H E H
        // N H N
        
        // Title at top
        inventory.setStack(4, createTitleItem("Heart Recipe"));
        
        // Nether stars
        ItemStack netherStar = new ItemStack(Items.NETHER_STAR);
        setItemName(netherStar, "Nether Star");
        
        inventory.setStack(0, netherStar);
        inventory.setStack(2, netherStar);
        inventory.setStack(6, netherStar);
        inventory.setStack(8, netherStar);
        
        // Heart fragments - only if enabled
        if (ModItems.HEART_FRAG != null) {
            ItemStack heartFragment = new ItemStack(ModItems.HEART_FRAG);
            setItemName(heartFragment, "Heart Fragment");
            
            inventory.setStack(1, heartFragment);
            inventory.setStack(3, heartFragment);
            inventory.setStack(5, heartFragment);
            inventory.setStack(7, heartFragment);
        } else {
            // Show disabled indicators
            ItemStack disabled = new ItemStack(Items.BARRIER);
            setItemName(disabled, "Heart Fragments Disabled");
            inventory.setStack(1, disabled);
            inventory.setStack(3, disabled);
            inventory.setStack(5, disabled);
            inventory.setStack(7, disabled);
        }
        
        // Enchanted golden apple in center
        ItemStack enchantedApple = new ItemStack(Items.ENCHANTED_GOLDEN_APPLE);
        setItemName(enchantedApple, "Enchanted Golden Apple");
        inventory.setStack(13, enchantedApple);
        
        // Result at bottom - only if heart items are enabled
        if (ModItems.HEART != null) {
            ItemStack result = new ItemStack(ModItems.HEART);
            setItemName(result, "Heart");
            inventory.setStack(22, result);
        } else {
            // Show a disabled indicator
            ItemStack disabled = new ItemStack(Items.BARRIER);
            setItemName(disabled, "Heart Items Disabled");
            inventory.setStack(22, disabled);
        }
        
        // Navigation arrows
        addNavigationArrows();
    }
    
    private void displayBeaconOfLifeRecipe() {
        // Recipe: Netherite blocks and hearts around a recovery compass
        // N H N
        // H R H
        // N H N
        
        // Title at top
        inventory.setStack(4, createTitleItem("Beacon of Life Recipe"));
        
        // Netherite blocks
        ItemStack netheriteBlock = new ItemStack(Items.NETHERITE_BLOCK);
        setItemName(netheriteBlock, "Netherite Block");
        
        inventory.setStack(0, netheriteBlock);
        inventory.setStack(2, netheriteBlock);
        inventory.setStack(6, netheriteBlock);
        inventory.setStack(8, netheriteBlock);
        
        // Hearts - only if enabled
        if (ModItems.HEART != null) {
            ItemStack heart = new ItemStack(ModItems.HEART);
            setItemName(heart, "Heart");
            
            inventory.setStack(1, heart);
            inventory.setStack(3, heart);
            inventory.setStack(5, heart);
            inventory.setStack(7, heart);
        } else {
            // Show disabled indicators
            ItemStack disabled = new ItemStack(Items.BARRIER);
            setItemName(disabled, "Heart Items Disabled");
            inventory.setStack(1, disabled);
            inventory.setStack(3, disabled);
            inventory.setStack(5, disabled);
            inventory.setStack(7, disabled);
        }
        
        // Recovery compass in center
        ItemStack recoveryCompass = new ItemStack(Items.RECOVERY_COMPASS);
        setItemName(recoveryCompass, "Recovery Compass");
        inventory.setStack(13, recoveryCompass);
        
        // Result at bottom
        ItemStack result = new ItemStack(ModItems.LIFE_BEACON);
        setItemName(result, "Beacon of Life");
        inventory.setStack(22, result);
        
        // Navigation arrows
        addNavigationArrows();
    }
    
    private void addNavigationArrows() {
        // Previous arrow (left side)
        if (currentRecipe > RECIPE_HEART_FRAGMENT) {
            ItemStack prevArrow = new ItemStack(Items.ARROW);
            setItemName(prevArrow, "← Previous Recipe");
            inventory.setStack(9, prevArrow);
        }
        
        // Next arrow (right side)
        if (currentRecipe < RECIPE_BEACON_OF_LIFE) {
            ItemStack nextArrow = new ItemStack(Items.ARROW);
            setItemName(nextArrow, "Next Recipe →");
            inventory.setStack(17, nextArrow);
        }
        
        // Page indicator
        ItemStack pageIndicator = new ItemStack(Items.PAPER);
        String recipeName = "";
        switch (currentRecipe) {
            case RECIPE_HEART_FRAGMENT:
                recipeName = "Heart Fragment (1/3)";
                break;
            case RECIPE_HEART_ITEM:
                recipeName = "Heart (2/3)";
                break;
            case RECIPE_BEACON_OF_LIFE:
                recipeName = "Beacon of Life (3/3)";
                break;
        }
        setItemName(pageIndicator, recipeName);
        inventory.setStack(10, pageIndicator);
    }
    
    private ItemStack createTitleItem(String title) {
        ItemStack titleItem = new ItemStack(Items.NAME_TAG);
        setItemName(titleItem, title);
        return titleItem;
    }
    
    private void setItemName(ItemStack stack, String name) {
        stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal(name).formatted(Formatting.YELLOW));
    }
    
    @Override
    public boolean canUse(PlayerEntity player) {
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
        // Check if the clicked slot is in our recipe inventory (slots 0-26)
        if (slotIndex >= 0 && slotIndex < 27 && actionType == SlotActionType.PICKUP) {
            Slot clickedSlot = this.slots.get(slotIndex);
            if (clickedSlot != null && clickedSlot.hasStack()) {
                ItemStack clickedStack = clickedSlot.getStack();
                
                if (clickedStack.contains(DataComponentTypes.CUSTOM_NAME)) {
                    Text customName = clickedStack.get(DataComponentTypes.CUSTOM_NAME);
                    String nameText = customName.getString();
                    
                    // Handle navigation buttons
                    if (nameText.equals("← Previous Recipe")) {
                        if (currentRecipe > RECIPE_HEART_FRAGMENT) {
                            currentRecipe--;
                            displayCurrentRecipe();
                        }
                        return;
                    } else if (nameText.equals("Next Recipe →")) {
                        if (currentRecipe < RECIPE_BEACON_OF_LIFE) {
                            currentRecipe++;
                            displayCurrentRecipe();
                        }
                        return;
                    }
                }
            }
        }
        super.onSlotClick(slotIndex, button, actionType, player);
    }
}