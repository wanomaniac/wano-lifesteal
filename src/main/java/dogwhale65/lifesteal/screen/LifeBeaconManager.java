package dogwhale65.lifesteal.screen;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import dogwhale65.lifesteal.LifestealFabric;
import dogwhale65.lifesteal.item.ModItems;

/**
 * Manages Life Beacon items in player inventory
 */
public class LifeBeaconManager {

    /**
     * Checks if a player has a Life Beacon in their inventory
     */
    public boolean hasLifeBeaconInInventory(PlayerEntity player) {
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (stack.getItem() == ModItems.LIFE_BEACON && !stack.isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Removes one Life Beacon from the player's inventory
     */
    public void removeLifeBeaconFromInventory(PlayerEntity player) {
        try {
            // Search through the player's inventory for Life Beacon items
            for (int i = 0; i < player.getInventory().size(); i++) {
                ItemStack stack = player.getInventory().getStack(i);

                // Check if this is a Life Beacon item
                if (stack.getItem() == ModItems.LIFE_BEACON && !stack.isEmpty()) {

                    // Remove one Life Beacon
                    stack.decrement(1);
                    player.getInventory().setStack(i, stack);

                    LifestealFabric.LOGGER.info("Removed Life Beacon from player inventory at slot " + i);
                    return;
                }
            }

            LifestealFabric.LOGGER.info("No Life Beacon found in player inventory");
        } catch (Exception e) {
            LifestealFabric.LOGGER.error("Error removing Life Beacon from inventory: " + e.getMessage());
        }
    }
}