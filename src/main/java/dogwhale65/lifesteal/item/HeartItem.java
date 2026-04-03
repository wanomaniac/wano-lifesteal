package dogwhale65.lifesteal.item;

import dogwhale65.lifesteal.config.LifestealServerConfig;
import dogwhale65.lifesteal.config.ClientSettingsManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/**
 * Heart item that can be consumed to gain an extra heart.
 * Tooltip is now handled through data components in Minecraft 1.21.6
 */
public class HeartItem extends Item {
    
    public HeartItem(Settings settings) {
        super(settings);
    }
    
    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack itemStack = user.getStackInHand(hand);
        
        // Prevent double consumption - only trigger from main hand
        if (hand != Hand.MAIN_HAND) {
            return ActionResult.PASS;
        }
        
        // Check if the item is actually a heart item (in case of off-hand interference)
        if (!itemStack.isOf(this)) {
            return ActionResult.PASS;
        }
        
        if (world.isClient()) {
            // Client side: just return success for animation, don't modify anything
            return ActionResult.SUCCESS;
        }
        
        // Server-side only logic
        // Get current max health
        double currentMaxHealth = user.getAttributeValue(EntityAttributes.MAX_HEALTH);
        
        // Check if player already has maximum hearts (from server config)
        double maxHealth = LifestealServerConfig.getInstance().getMaxHealth();
        if (currentMaxHealth >= maxHealth) {
            user.sendMessage(Text.literal("§cYou already have maximum hearts! (Max: " + LifestealServerConfig.getInstance().getMaxHearts() + ")"), true);
            return ActionResult.FAIL;
        }
        
        // Get the attribute instance and directly set the base value
        var attribute = user.getAttributeInstance(EntityAttributes.MAX_HEALTH);
        if (attribute != null) {
            // Store current health before modification
            float currentHealth = user.getHealth();
            
            // Directly set the base value to current + 2
            double newMaxHealth = currentMaxHealth + 2.0;
            attribute.setBaseValue(newMaxHealth);
            
            // Set health based on config - full heart or empty heart
            if (LifestealServerConfig.getInstance().isFullHeartOnUse()) {
                // Full heart: add 2.0f to current health
                user.setHealth(Math.min(currentHealth + 2.0f, (float) newMaxHealth));
            } else {
                // Empty heart: keep current health, just ensure it doesn't exceed new max
                user.setHealth(Math.min(currentHealth, (float) newMaxHealth));
            }
            
            // Play sound if enabled in client settings (only on client side)
            boolean shouldPlaySound = true;
            if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
                shouldPlaySound = ClientSettingsManager.getInstance().shouldPlaySounds();
            }
            if (shouldPlaySound) {
                world.playSound(null, user.getX(), user.getY(), user.getZ(),
                    SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0F, 1.0F);
            }
            
            // Show message if enabled in client settings (only check on client side)
            boolean shouldShowMessage = true;
            if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
                shouldShowMessage = ClientSettingsManager.getInstance().shouldShowHeartChangeMessages();
            }
            if (shouldShowMessage) {
                user.sendMessage(Text.literal("§aYou gained an extra heart! (" + (newMaxHealth/2.0) + " hearts total)"), true);
            }
            
            // Consume the item
            if (!user.getAbilities().creativeMode) {
                itemStack.decrement(1);
            }
            
            return ActionResult.CONSUME;
        }
        
        return ActionResult.FAIL;
    }
    
    // Note: appendTooltip is deprecated in Minecraft 1.21.6
    // Tooltips are now handled through data components
    // The tooltip text "Consume this to gain an extra heart!"
    // should be added through the data generation system
}