package dogwhale65.lifesteal.command;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import dogwhale65.lifesteal.item.ModItems;
import dogwhale65.lifesteal.screen.ReviveScreenHandler;
import dogwhale65.lifesteal.screen.ReviveLogic;
import dogwhale65.lifesteal.config.LifestealServerConfig;
import dogwhale65.lifesteal.LifestealFabric;
import dogwhale65.lifesteal.util.PlayerNbtUtil;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.PlayerConfigEntry;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;

public class ModCommandFunctions {

    public static int addPlayerHealth(ServerCommandSource source, String playerName, int amount) {
        var player = source.getServer().getPlayerManager().getPlayer(playerName);
        if (player == null) {
            if(LifestealFabric.utils.doesNbtPlayerDataExist(playerName)){
                LifestealFabric.utils.writeHealthToNbtPlayer(playerName, LifestealFabric.utils.getHealthFromNbtPlayer(playerName) + amount);
                source.sendFeedback(() -> Text.literal("§a" + playerName + "(OFFLINE) has added " + amount + " hearts"), true);
                return 1;
            } else {
                source.sendFeedback(() -> Text.literal("§cPlayer not found!"), false);
                return 0;
            }
        }

        player.getAttributeInstance(EntityAttributes.MAX_HEALTH).setBaseValue(player.getMaxHealth() + amount);
        source.sendFeedback(() -> Text.literal("§a" + playerName + " has added " + amount + " hearts"), true);
        return 1;
    }

    public static int removePlayerHealth(ServerCommandSource source, String playerName, int amount) {
        var player = source.getServer().getPlayerManager().getPlayer(playerName);
        if (player == null) {
            source.sendFeedback(() -> Text.literal("§cPlayer not found!"), false);
            return 0;
        }

        if((player.getMaxHealth() - amount) == 0) source.sendFeedback(() -> Text.literal("§c Invalid as the player has less or equal hearts than you are trying to remove.!"), false);
        player.getAttributeInstance(EntityAttributes.MAX_HEALTH).setBaseValue(player.getMaxHealth() - amount);
        source.sendFeedback(() -> Text.literal("§a" + playerName + " has added " + amount + " hearts"), true);
        return 1;
    }

    // Death type is now managed by server config
    public static int getPlayerHealth(ServerCommandSource source, String playerName) {
        var player = source.getServer().getPlayerManager().getPlayer(playerName);
        if (player == null) {
            source.sendFeedback(() -> Text.literal("§cPlayer not found!"), false);
            return 0;
        }
        double current = player.getHealth();
        double max = player.getMaxHealth();
        source.sendFeedback(() -> Text.literal("§a" + playerName + " has §f" + current + "§a / §f" + max + " hearts"), true);
        return 1;
    }

    public static int getAllPlayersHealth(ServerCommandSource source) {
        var players = source.getServer().getPlayerManager().getPlayerList();
        if (players.isEmpty()) {
            source.sendFeedback(() -> Text.literal("§cNo players online!"), false);
            return 0;
        }

        for (var player : players) {
            double current = player.getHealth();
            double max = player.getMaxHealth();
            source.sendFeedback(() -> Text.literal("§a" + player.getName().getString() + " has §f" + current + "§a / §f" + max + " hearts"), true);
        }
        return 1;
    }

    public static int setPlayerMaxHealth(ServerCommandSource source, String playerName, int amount) {
        var player = source.getServer().getPlayerManager().getPlayer(playerName);
        if (player == null) {
            source.sendFeedback(() -> Text.literal("§cPlayer not found!"), false);
            return 0;
        }
        player.getAttributeInstance(EntityAttributes.MAX_HEALTH).setBaseValue(amount);
        source.sendFeedback(() -> Text.literal("§aSet " + playerName + "'s health to " + amount), true);
        return 1;
    }

    public static int resetPlayerMaxHealth(ServerCommandSource source, String playerName) {
        LifestealServerConfig config = LifestealServerConfig.getInstance();
        var player = source.getServer().getPlayerManager().getPlayer(playerName);
        if (player == null) {
            source.sendFeedback(() -> Text.literal("§cPlayer not found!"), false);
            return 0;
        }
        player.getAttributeInstance(EntityAttributes.MAX_HEALTH).setBaseValue(config.getDefaultHearts());
        source.sendFeedback(() -> Text.literal("§aReset " + playerName + "'s health"), true);
        return 1;
    }

    public static int setAllPlayersHealth(ServerCommandSource source, int amount) {
        source.getServer().getPlayerManager().getPlayerList().forEach(p -> p.getAttributeInstance(EntityAttributes.MAX_HEALTH).setBaseValue(amount));
        source.sendFeedback(() -> Text.literal("§aSet all players' health to " + amount), true);
        return 1;
    }

    public static int resetAllPlayersHealth(ServerCommandSource source) {
        LifestealServerConfig config = LifestealServerConfig.getInstance();
        source.getServer().getPlayerManager().getPlayerList().forEach(p -> p.getAttributeInstance(EntityAttributes.MAX_HEALTH).setBaseValue(config.getDefaultHearts()));
        source.sendFeedback(() -> Text.literal("§aReset all players' health"), true);
        return 1;
    }

    public static int withdraw(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerCommandSource source = context.getSource();
        if (source.getPlayer() == null){
            return 0;
        }

        ServerPlayerEntity player = source.getPlayer();
        LifestealServerConfig config = LifestealServerConfig.getInstance();
        
        // Check if heart items are enabled
        if (!config.isHeartItemEnabled() || ModItems.HEART == null) {
            LifestealFabric.LOGGER.info("[DEBUG] Withdraw command blocked - heart items are disabled or not registered");
            source.sendFeedback(() -> Text.literal("§8[§4✕§8] Heart items are disabled on this server!"), false);
            return 0;
        }
        
        // Check if withdraw command is enabled
        if (!config.isWithdrawCommandEnabled()) {
            LifestealFabric.LOGGER.info("[DEBUG] Withdraw command blocked - withdraw command is disabled");
            source.sendFeedback(() -> Text.literal("§8[§4✕§8] Withdraw command is disabled on this server!"), false);
            return 0;
        }

        // Check if player is in spectator mode
        if (player.isSpectator()) {
            source.sendFeedback(() -> Text.literal("§8[§4✕§8] You cannot withdraw hearts while in spectator mode!"), false);
            return 0;
        }

        int amount = context.getArgument("amount", Integer.class);
        double heartValue = amount * 2;
        double playerMaxHealth = player.getAttributeInstance(EntityAttributes.MAX_HEALTH).getValue();

        if (amount < 20) {
            if (heartValue < playerMaxHealth) {
                // Check if player has enough inventory space
                ItemStack heartsToWithdraw = new ItemStack(ModItems.HEART, amount);
                
                // Check inventory space BEFORE reducing health
                PlayerInventory inv = player.getInventory();
                boolean hasSpace = false;
                for (int i = 0; i < 36; i++) { // Check main inventory + hotbar
                    if (inv.getStack(i).isEmpty()) {
                        hasSpace = true;
                        break;
                    }
                }
                
                // If CANCEL mode and no inventory space, don't proceed at all
                if (config.isWithdrawFullInventoryActionCancel() && !hasSpace) {
                    source.sendFeedback(() -> Text.literal("§8[§4✕§8] You cannot withdraw " + amount + " hearts, your inventory is full!"), false);
                    return 0;
                }
                
                // Proceed with withdrawal - reduce health first (only if we can proceed)
                player.getAttributeInstance(EntityAttributes.MAX_HEALTH).setBaseValue(playerMaxHealth - heartValue);
                player.setHealth(player.getHealth());
                
                // Try to place items in inventory slots (0-35: main inventory + hotbar)
                // First try to stack with existing heart items
                int remainingAmount = amount;
                for (int i = 0; i < 36; i++) {
                    ItemStack slotStack = inv.getStack(i);
                    if (!slotStack.isEmpty() && slotStack.getItem() == ModItems.HEART && slotStack.getCount() < slotStack.getMaxCount()) {
                        // Add to existing heart stack
                        int spaceAvailable = slotStack.getMaxCount() - slotStack.getCount();
                        int amountToAdd = Math.min(remainingAmount, spaceAvailable);
                        slotStack.increment(amountToAdd);
                        remainingAmount -= amountToAdd;
                        if (remainingAmount <= 0) {
                            break;
                        }
                    }
                }

                // Then place remaining items in empty slots
                for (int i = 0; remainingAmount > 0 && i < 36; i++) {
                    ItemStack slotStack = inv.getStack(i);
                    if (slotStack.isEmpty()) {
                        int amountToPlace = Math.min(remainingAmount, ModItems.HEART.getMaxCount());
                        inv.setStack(i, new ItemStack(ModItems.HEART, amountToPlace));
                        remainingAmount -= amountToPlace;
                    }
                }

                boolean placed = remainingAmount == 0;
                
                if (placed) {
                    source.sendFeedback(() -> Text.literal("§8[§a✓§8] You have withdrawn " + amount + " hearts!"), false);
                } else {
                    // Inventory is full - this should only happen in DROP mode
                    // because CANCEL mode should have returned early
                    player.dropItem(heartsToWithdraw, false);
                    source.sendFeedback(() -> Text.literal("§8[§a✓§8] You have withdrawn " + amount + " hearts! Items dropped on ground."), false);
                }
                return 1;
            } else {
                source.sendFeedback(() -> Text.literal("§8[§4✕§8] Not enough hearts to withdraw."), false);
                return 0;
            }
        } else {
            source.sendFeedback(() -> Text.literal("§cYou do not have enough hearts to withdraw " + amount + "§c."), false);
            return 0;
        }
    }

    public static int revive(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerCommandSource source = context.getSource();
        ServerPlayerEntity player = source.getPlayer();
        if (source.getPlayer() == null){
            return 0;
        }
        
        assert player != null;
        // Open the ReviveScreenHandler properly
        player.openHandledScreen(new NamedScreenHandlerFactory() {
            @Override
            public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity playerEntity) {
                return new ReviveScreenHandler(syncId, playerInventory, player.getEntityWorld().getServer());
            }

            @Override
            public Text getDisplayName() {
                return Text.literal("Revive Player");
            }
        });

        return 1;
    }

    public static int revivePlayer(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerCommandSource source = context.getSource();
        ServerPlayerEntity operator = source.getPlayer();
        
        if (operator == null) {
            source.sendFeedback(() -> Text.literal("§cThis command can only be run by a player."), false);
            return 0;
        }
        
        String playerInput = com.mojang.brigadier.arguments.StringArgumentType.getString(context, "player");
        net.minecraft.server.MinecraftServer server = source.getServer();
        
        // Try to find the player by name or UUID
        java.util.Optional<PlayerConfigEntry> profileOpt;
        
        // First try to parse as UUID
        try {
            java.util.UUID uuid = java.util.UUID.fromString(playerInput);
            profileOpt = server.getApiServices().nameToIdCache().getByUuid(uuid);
        } catch (IllegalArgumentException e) {
            // Not a valid UUID, try by name
            profileOpt = server.getApiServices().nameToIdCache().findByName(playerInput);
        }
        
        if (profileOpt.isEmpty()) {
            source.sendFeedback(() -> Text.literal("§cPlayer not found: " + playerInput), false);
            return 0;
        }
        
        PlayerConfigEntry profile = profileOpt.get();
        String playerName = profile.name();
        
        // Create ReviveLogic instance to handle the revival
        java.util.Map<java.util.UUID, Long> lastReviveTimestamps = new java.util.HashMap<>();
        ReviveLogic reviveLogic = new ReviveLogic(server, operator, lastReviveTimestamps);
        
        // Attempt to revive the player
        if (reviveLogic.revivePlayer(playerName)) {
            source.sendFeedback(() -> Text.literal("§aSuccessfully revived " + playerName + "!"), true);
            
            // Log the revival
            dogwhale65.lifesteal.LifestealFabric.LOGGER.info("Operator " + operator.getName().getString() + " revived player " + playerName + " using command");
        } else {
            source.sendFeedback(() -> Text.literal("§cFailed to revive " + playerName + ". They may not be dead or there was an error."), false);
        }
        
        return 1;
    }

    public static int spectatorDeathType(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        context.getSource().sendMessage(Text.literal("§7Death type is configured in the server config file:"));
        context.getSource().sendMessage(Text.literal("§7Set 'deathBanType' to 'SPECTATOR' in lifesteal-config.json"));
        context.getSource().sendMessage(Text.literal("§7Then use /lifesteal-config reload to apply changes"));
        return 1;
    }
    
    public static int banDeathType(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        context.getSource().sendMessage(Text.literal("§7Death type is configured in the server config file:"));
        context.getSource().sendMessage(Text.literal("§7Set 'deathBanType' to 'BAN' in lifesteal-config.json"));
        context.getSource().sendMessage(Text.literal("§7Then use /lifesteal-config reload to apply changes"));
        return 1;
    }

    public static int testingCommand(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerCommandSource source = context.getSource();
        source.sendFeedback(() -> Text.literal("§aTesting command executed successfully! Commands *should* be working!"), false);
        return 1;
    }

    public static int deathBan(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        String playerInput = com.mojang.brigadier.arguments.StringArgumentType.getString(context, "player");
        ServerCommandSource source = context.getSource();
        net.minecraft.server.MinecraftServer server = source.getServer();
        LifestealServerConfig config = LifestealServerConfig.getInstance();

        server.getApiServices().nameToIdCache().findByName(playerInput).ifPresentOrElse(gameProfile -> {
            net.minecraft.server.BannedPlayerList bannedPlayerList = server.getPlayerManager().getUserBanList();
            net.minecraft.server.BannedPlayerEntry banEntry = new net.minecraft.server.BannedPlayerEntry(
                    gameProfile,
                    null, // ban date
                    source.getName(), // source
                    null, // expiration date
                    config.getFinalDeathMessage() // reason
            );
            bannedPlayerList.add(banEntry);

            ServerPlayerEntity playerToBan = server.getPlayerManager().getPlayer(gameProfile.id());
            if (playerToBan != null) {
                // Send custom message
                playerToBan.networkHandler.disconnect(Text.literal(config.getFinalDeathMessage()));


                // Play sound (if possible)
                try {
                    String soundId = config.getFinalDeathSound();
                    net.minecraft.util.Identifier soundIdentifier = net.minecraft.util.Identifier.of(soundId);
                    playerToBan.getEntityWorld().playSound(null, playerToBan.getBlockPos(),
                        net.minecraft.registry.Registries.SOUND_EVENT.get(soundIdentifier),
                        net.minecraft.sound.SoundCategory.PLAYERS, 1.0f, 1.0f);
                } catch (Exception ignored) {}

                // Spawn particle (if possible)
                try {
                    String particleId = config.getFinalDeathParticle();
                    net.minecraft.particle.ParticleEffect effect = null;
                    switch (particleId) {
                        case "minecraft:explosion":
                            effect = net.minecraft.particle.ParticleTypes.EXPLOSION;
                            break;
                        case "minecraft:smoke":
                            effect = net.minecraft.particle.ParticleTypes.SMOKE;
                            break;
                        case "minecraft:flame":
                            effect = net.minecraft.particle.ParticleTypes.FLAME;
                            break;
                        case "minecraft:cloud":
                            effect = net.minecraft.particle.ParticleTypes.CLOUD;
                            break;
                        // Add more mappings as needed
                    }
                    if (effect != null) {
                        playerToBan.getEntityWorld().spawnParticles(
                            effect,
                            playerToBan.getX(), playerToBan.getY() + 1, playerToBan.getZ(),
                            30, 0.5, 0.5, 0.5, 0.1);
                    }
                } catch (Exception ignored) {}

                // Handle finalDeathActions (firework, lightning, etc.)
                String[] actions = config.getFinalDeathActions();
                if (actions != null) {
                    for (String action : actions) {
                        switch (action.toLowerCase()) {
                            case "firework":
                                try {
                                    net.minecraft.entity.EntityType.FIREWORK_ROCKET.spawn(
                                        (net.minecraft.server.world.ServerWorld) playerToBan.getEntityWorld(),
                                        null, // Consumer<Entity>
                                        playerToBan.getBlockPos().up(),
                                        net.minecraft.entity.SpawnReason.TRIGGERED,
                                        true,
                                        true
                                    );
                                } catch (Exception ignored) {}
                                break;
                            case "lightning":
                                try {
                                    net.minecraft.entity.EntityType.LIGHTNING_BOLT.spawn(
                                        (net.minecraft.server.world.ServerWorld) playerToBan.getEntityWorld(),
                                        null, // Consumer<Entity>
                                        playerToBan.getBlockPos(),
                                        net.minecraft.entity.SpawnReason.TRIGGERED,
                                        true,
                                        true
                                    );
                                } catch (Exception ignored) {}
                                break;
                            // Add more actions as needed
                        }
                    }
                }
            }

            source.sendFeedback(() -> Text.literal("§a" + playerInput + " has been death-banned."), false);
        }, () -> {
            source.sendFeedback(() -> Text.literal("§cPlayer not found: " + playerInput), false);
        });

        return 1;
    }
    
    /**
     * Check if player has enough inventory space for the given item stack
     */
    // private static boolean hasInventorySpace(ServerPlayerEntity player, ItemStack itemStack) {
    //     PlayerInventory inventory = player.getInventory();
    //     int remainingAmount = itemStack.getCount();
        
    //     // Check each slot in the main inventory (0-35) and hotbar (0-8)
    //     for (int i = 0; i < inventory.size(); i++) {
    //         ItemStack slotStack = inventory.getStack(i);
            
    //         if (slotStack.isEmpty()) {
    //             // Empty slot can hold a full stack
    //             remainingAmount -= itemStack.getMaxCount();
    //         } else if (slotStack.isOf(itemStack.getItem()) && slotStack.getCount() < slotStack.getMaxCount()) {
    //             // Partial stack of the same item
    //             remainingAmount -= (slotStack.getMaxCount() - slotStack.getCount());
    //         }
            
    //         if (remainingAmount <= 0) {
    //             return true; // Found enough space
    //         }
    //     }
        
    //     return false; // Not enough space
    // }
}
