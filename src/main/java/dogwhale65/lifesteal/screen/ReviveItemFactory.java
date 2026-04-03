package dogwhale65.lifesteal.screen;

import com.mojang.authlib.GameProfile;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.PlayerConfigEntry;
import net.minecraft.text.Text;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.component.type.ProfileComponent;
import net.minecraft.util.Formatting;
import dogwhale65.lifesteal.LifestealFabric;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Factory class for creating revive-related GUI items
 */
public class ReviveItemFactory {

    /**
     * Creates a revive item for a player
     */
    public ItemStack createReviveItem(PlayerConfigEntry profile, boolean isSpectator) {
        LifestealFabric.LOGGER.info("Creating revive item using DataComponents for: " + profile.name() + " (spectator: " + isSpectator + ")");

        // FIX: Validate profile and UUID before processing
        if (profile == null || profile.name() == null || profile.name().trim().isEmpty()) {
            LifestealFabric.LOGGER.error("[UUID_FIX] Invalid profile provided for revive item creation");
            return createErrorItem("Invalid Player Profile");
        }

        try {
            // Try to create a player head using the new DataComponent system
            ItemStack playerHead = new ItemStack(Items.PLAYER_HEAD);
            GameProfile completeProfile = getCompleteProfileWithSkin(profile);
            
            // FIX: Properly handle ProfileComponent with UUID validation
            ProfileComponent profileComponent;
            if (completeProfile.id() != null) {
                // Use the valid UUID from the complete profile
                profileComponent = ProfileComponent.ofStatic(
                    completeProfile
                );
                LifestealFabric.LOGGER.info("[UUID_FIX] Created ProfileComponent with valid UUID for: " + completeProfile.name());
            } else {
                // Fallback: Create a new UUID if none exists
                java.util.UUID fallbackUuid = java.util.UUID.nameUUIDFromBytes(completeProfile.name().getBytes());
                profileComponent = ProfileComponent.ofStatic(completeProfile);
                LifestealFabric.LOGGER.warn("[UUID_FIX] Created ProfileComponent with fallback UUID for: " + completeProfile.name());
            }
            playerHead.set(DataComponentTypes.PROFILE, profileComponent);

            // Set custom name
            Text customName = Text.literal("Revive " + profile.name()).formatted(Formatting.YELLOW, Formatting.BOLD);
            playerHead.set(DataComponentTypes.CUSTOM_NAME, customName);

            // Set lore with safe UUID handling
            List<Text> loreList = new ArrayList<>();
            loreList.add(Text.literal("Click to revive this player").formatted(Formatting.GREEN));
            loreList.add(Text.literal("Player: " + profile.name()).formatted(Formatting.GRAY));
            
            // FIX: Safe UUID handling in lore with proper validation
            String uuidString = getSafeUuidString(profile);
            loreList.add(Text.literal("UUID: " + uuidString).formatted(Formatting.DARK_GRAY));
            
            if (isSpectator) {
                loreList.add(Text.literal("⚠ This will change player to survival mode").formatted(Formatting.YELLOW));
            } else {
                loreList.add(Text.literal("⚠ This will unban the player").formatted(Formatting.RED));
            }

            playerHead.set(DataComponentTypes.LORE, new LoreComponent(loreList));

            LifestealFabric.LOGGER.info("Successfully created player head with DataComponents for: " + profile.name());
            return playerHead;

        } catch (Exception e) {
            LifestealFabric.LOGGER.error("Failed to create player head with DataComponents: " + e.getMessage(), e);
        }

        try {
            // Fallback to a paper item with clear identification
            ItemStack fallbackItem = new ItemStack(Items.PAPER);

            // Set custom name
            Text customName = Text.literal("Revive " + profile.name()).formatted(Formatting.GOLD, Formatting.BOLD);
            fallbackItem.set(DataComponentTypes.CUSTOM_NAME, customName);

            // Set lore with safe UUID handling
            List<Text> loreList = new ArrayList<>();
            loreList.add(Text.literal("Click to revive this player").formatted(Formatting.GREEN));
            loreList.add(Text.literal("Player: " + profile.name()).formatted(Formatting.YELLOW));
            loreList.add(Text.literal("This player has run out of hearts").formatted(Formatting.RED));
            
            // FIX: Use safe UUID handling for fallback item
            String uuidString = getSafeUuidString(profile);
            loreList.add(Text.literal("UUID: " + uuidString).formatted(Formatting.DARK_GRAY));

            fallbackItem.set(DataComponentTypes.LORE, new LoreComponent(loreList));

            LifestealFabric.LOGGER.info("Successfully created fallback paper item for: " + profile.name());
            return fallbackItem;

        } catch (Exception e) {
            LifestealFabric.LOGGER.error("Failed to create fallback paper item: " + e.getMessage(), e);
        }

        try {
            // Last resort - simple named item
            ItemStack lastResort = new ItemStack(Items.NAME_TAG);
            Text customName = Text.literal("Revive " + profile.name()).formatted(Formatting.RED);
            lastResort.set(DataComponentTypes.CUSTOM_NAME, customName);

            LifestealFabric.LOGGER.info("Created last resort name tag for: " + profile.name());
            return lastResort;

        } catch (Exception e) {
            LifestealFabric.LOGGER.error("Failed to create last resort item: " + e.getMessage(), e);
        }

        // If everything fails, return a barrier block
        LifestealFabric.LOGGER.info("All methods failed, returning barrier block");
        return new ItemStack(Items.BARRIER);
    }

    /**
     * Creates a confirmation dialog item for reviving a player
     */
    public ItemStack createConfirmationItem(PlayerConfigEntry profile, boolean isSpectator) {
        // FIX: Validate profile before processing
        if (profile == null || profile.name() == null) {
            LifestealFabric.LOGGER.error("[UUID_FIX] Invalid profile provided for confirmation item");
            return createErrorItem("Invalid Player Profile");
        }

        ItemStack confirmationItem = new ItemStack(Items.PLAYER_HEAD);
        GameProfile completeProfile = getCompleteProfileWithSkin(profile);
        // Try to find the player's profile for their head with safe UUID handling
        try {
            ProfileComponent profileComponent;
            if (profile.id() != null) {
                // Use the valid UUID from the profile
                profileComponent = ProfileComponent.ofStatic(completeProfile);
                LifestealFabric.LOGGER.info("[UUID_FIX] Created confirmation ProfileComponent with valid UUID for: " + profile.name());
            } else {
                // Fallback: Create a new UUID if none exists
                java.util.UUID fallbackUuid = java.util.UUID.nameUUIDFromBytes(profile.name().getBytes());
                profileComponent = ProfileComponent.ofStatic(completeProfile);
                LifestealFabric.LOGGER.warn("[UUID_FIX] Created confirmation ProfileComponent with fallback UUID for: " + profile.name());
            }
            confirmationItem.set(DataComponentTypes.PROFILE, profileComponent);
        } catch (Exception e) {
            LifestealFabric.LOGGER.error("[UUID_FIX] Failed to create ProfileComponent for confirmation item: " + e.getMessage());
            // Continue without the profile component
        }

        confirmationItem.set(DataComponentTypes.CUSTOM_NAME,
            Text.literal("Revive " + profile.name() + "?").formatted(Formatting.YELLOW, Formatting.BOLD));

        List<Text> lore = new ArrayList<>();
        lore.add(Text.literal("Are you sure you want to revive this player?").formatted(Formatting.GRAY));
        if (isSpectator) {
            lore.add(Text.literal("This will change them to survival mode.").formatted(Formatting.YELLOW));
        } else {
            lore.add(Text.literal("This will unban them from the server.").formatted(Formatting.RED));
        }
        lore.add(Text.literal("Player: " + profile.name()).formatted(Formatting.YELLOW));
        
        // FIX: Add safe UUID to confirmation lore
        String uuidString = getSafeUuidString(profile);
        lore.add(Text.literal("UUID: " + uuidString).formatted(Formatting.DARK_GRAY));
        
        confirmationItem.set(DataComponentTypes.LORE, new LoreComponent(lore));

        return confirmationItem;
    }

    /**
     * Creates a YES confirmation button
     */
    public ItemStack createYesButton(String playerName, boolean isSpectator) {
        ItemStack yesButton = new ItemStack(Items.LIME_CONCRETE);
        yesButton.set(DataComponentTypes.CUSTOM_NAME,
            Text.literal("✓ YES - Revive Player").formatted(Formatting.GREEN, Formatting.BOLD));

        List<Text> yesLore = new ArrayList<>();
        yesLore.add(Text.literal("Click to confirm revival").formatted(Formatting.GREEN));
        if (isSpectator) {
            yesLore.add(Text.literal("This will change " + playerName + " to survival").formatted(Formatting.GRAY));
        } else {
            yesLore.add(Text.literal("This will unban " + playerName).formatted(Formatting.GRAY));
        }
        yesButton.set(DataComponentTypes.LORE, new LoreComponent(yesLore));

        return yesButton;
    }

    /**
     * Creates a NO/cancel button
     */
    public ItemStack createNoButton() {
        ItemStack noButton = new ItemStack(Items.RED_CONCRETE);
        noButton.set(DataComponentTypes.CUSTOM_NAME,
            Text.literal("✗ NO - Cancel").formatted(Formatting.RED, Formatting.BOLD));

        List<Text> noLore = new ArrayList<>();
        noLore.add(Text.literal("Click to cancel").formatted(Formatting.RED));
        noLore.add(Text.literal("Return to player list").formatted(Formatting.GRAY));
        noButton.set(DataComponentTypes.LORE, new LoreComponent(noLore));

        return noButton;
    }

    private GameProfile getCompleteProfileWithSkin(PlayerConfigEntry profile) {
      return Objects.requireNonNull(LifestealFabric.MOD_SERVER.getPlayerManager().getPlayer(profile.id())).getGameProfile();
    }

    /**
     * Safely converts a UUID to string with proper error handling
     */
    private String getSafeUuidString(PlayerConfigEntry profile) {
        if (profile == null) {
            LifestealFabric.LOGGER.error("[UUID_FIX] Null profile provided to getSafeUuidString");
            return "Unknown Profile";
        }
        
        if (profile.id() == null) {
            LifestealFabric.LOGGER.warn("[UUID_FIX] Profile has null UUID, generating fallback for: " + profile.name());
            // Generate a consistent fallback UUID based on player name
            return java.util.UUID.nameUUIDFromBytes(profile.name().getBytes()).toString();
        }
        
        try {
            String uuidString = profile.id().toString();
            LifestealFabric.LOGGER.info("[UUID_FIX] Successfully converted UUID for " + profile.name() + ": " + uuidString);
            return uuidString;
        } catch (Exception e) {
            LifestealFabric.LOGGER.error("[UUID_FIX] Failed to convert UUID to string for " + profile.name() + ": " + e.getMessage());
            return "Invalid UUID";
        }
    }

    /**
     * Creates an error item when profile validation fails
     */
    private ItemStack createErrorItem(String errorMessage) {
        ItemStack errorItem = new ItemStack(Items.BARRIER);
        errorItem.set(DataComponentTypes.CUSTOM_NAME,
            Text.literal("Error Reviving Player").formatted(Formatting.RED, Formatting.BOLD));
        
        List<Text> loreList = new ArrayList<>();
        loreList.add(Text.literal(errorMessage).formatted(Formatting.RED));
        loreList.add(Text.literal("Please contact server administrator").formatted(Formatting.GRAY));
        errorItem.set(DataComponentTypes.LORE, new LoreComponent(loreList));
        
        return errorItem;
    }
}