package dogwhale65.lifesteal.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import dogwhale65.lifesteal.LifestealFabric;
import dogwhale65.lifesteal.screen.ReviveScreenHandler;

/**
 * Life Beacon item that can be used to revive players.
 * Tooltip is now handled through data components in Minecraft 1.21.6
 */
public class LifeBeaconItem extends Item {
    
    public LifeBeaconItem(Settings settings) {
        super(settings);
        LifestealFabric.LOGGER.info("[DEBUG] LifeBeaconItem constructed with settings: " + settings);
    }
    
    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (!world.isClient() && user instanceof ServerPlayerEntity serverPlayer) {
            // Create screen handler factory
            NamedScreenHandlerFactory screenHandlerFactory = new SimpleNamedScreenHandlerFactory(
                (syncId, inventory, player) -> new ReviveScreenHandler(syncId, inventory, serverPlayer.getEntityWorld().getServer()),
                Text.literal("Revive Players")
            );
            
            // Open the screen for the player
            serverPlayer.openHandledScreen(screenHandlerFactory);
            
            return ActionResult.SUCCESS;
        }
        
        return ActionResult.PASS;
    }
    
    // Note: appendTooltip is deprecated in Minecraft 1.21.6
    // Tooltips are now handled through data components
    // The tooltip text "Right-Click this to bring someone back to life!"
    // should be added through the data generation system
}