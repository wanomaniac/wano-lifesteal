package dogwhale65.lifesteal.command;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import dogwhale65.lifesteal.config.LifestealServerConfig;
import dogwhale65.lifesteal.screen.RecipeScreenHandler;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public class RecipeDisplayFunctions {
    
    public static int displayRecipes(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerCommandSource source = context.getSource();
        ServerPlayerEntity player = source.getPlayer();
        
        if (player == null) {
            source.sendFeedback(() -> Text.literal("§cThis command can only be run by a player."), false);
            return 0;
        }
        
        LifestealServerConfig config = LifestealServerConfig.getInstance();
        
        if (config.shouldDisplayRecipesAsText()) {
            // Display recipes as text in chat
            displayRecipesAsText(source);
        } else {
            // Display recipes in UI
            displayRecipesInUI(player);
        }
        
        return 1;
    }
    
    private static void displayRecipesAsText(ServerCommandSource source) {
        source.sendFeedback(() -> Text.literal("§6=== LifeSteal Recipes ==="), false);
        source.sendFeedback(() -> Text.literal(""), false);
        
        // Heart Fragment Recipe
        source.sendFeedback(() -> Text.literal("§e1. Heart Fragment Recipe:"), false);
        source.sendFeedback(() -> Text.literal("§7Pattern:"), false);
        source.sendFeedback(() -> Text.literal("§7  D D D"), false);
        source.sendFeedback(() -> Text.literal("§7  D T D"), false);
        source.sendFeedback(() -> Text.literal("§7  D D D"), false);
        source.sendFeedback(() -> Text.literal("§7Where:"), false);
        source.sendFeedback(() -> Text.literal("§7  D = Diamond Block"), false);
        source.sendFeedback(() -> Text.literal("§7  T = Totem of Undying"), false);
        source.sendFeedback(() -> Text.literal("§7Result: 1 Heart Fragment"), false);
        source.sendFeedback(() -> Text.literal(""), false);
        
        // Heart Item Recipe
        source.sendFeedback(() -> Text.literal("§e2. Heart Recipe:"), false);
        source.sendFeedback(() -> Text.literal("§7Pattern:"), false);
        source.sendFeedback(() -> Text.literal("§7  N H N"), false);
        source.sendFeedback(() -> Text.literal("§7  H E H"), false);
        source.sendFeedback(() -> Text.literal("§7  N H N"), false);
        source.sendFeedback(() -> Text.literal("§7Where:"), false);
        source.sendFeedback(() -> Text.literal("§7  N = Nether Star"), false);
        source.sendFeedback(() -> Text.literal("§7  H = Heart Fragment"), false);
        source.sendFeedback(() -> Text.literal("§7  E = Enchanted Golden Apple"), false);
        source.sendFeedback(() -> Text.literal("§7Result: 1 Heart"), false);
        source.sendFeedback(() -> Text.literal(""), false);
        
        // Beacon of Life Recipe
        source.sendFeedback(() -> Text.literal("§e3. Beacon of Life Recipe:"), false);
        source.sendFeedback(() -> Text.literal("§7Pattern:"), false);
        source.sendFeedback(() -> Text.literal("§7  N H N"), false);
        source.sendFeedback(() -> Text.literal("§7  H R H"), false);
        source.sendFeedback(() -> Text.literal("§7  N H N"), false);
        source.sendFeedback(() -> Text.literal("§7Where:"), false);
        source.sendFeedback(() -> Text.literal("§7  N = Netherite Block"), false);
        source.sendFeedback(() -> Text.literal("§7  H = Heart"), false);
        source.sendFeedback(() -> Text.literal("§7  R = Recovery Compass"), false);
        source.sendFeedback(() -> Text.literal("§7Result: 1 Beacon of Life"), false);
        source.sendFeedback(() -> Text.literal(""), false);
        
        source.sendFeedback(() -> Text.literal("§6=== End of Recipes ==="), false);
    }
    
    private static void displayRecipesInUI(ServerPlayerEntity player) {
        // Open the RecipeScreenHandler properly
        player.openHandledScreen(new NamedScreenHandlerFactory() {
            @Override
            public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity playerEntity) {
                return new RecipeScreenHandler(syncId, playerInventory);
            }

            @Override
            public Text getDisplayName() {
                return Text.literal("LifeSteal Recipes");
            }
        });
    }
}