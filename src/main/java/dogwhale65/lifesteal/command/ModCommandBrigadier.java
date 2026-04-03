package dogwhale65.lifesteal.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;

import dogwhale65.lifesteal.config.LifestealServerConfig;
import dogwhale65.lifesteal.config.ClientSettingsManager;
import dogwhale65.lifesteal.LifestealFabric;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.command.DefaultPermissions;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public class ModCommandBrigadier {

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        LifestealServerConfig config = LifestealServerConfig.getInstance();
        LifestealFabric.LOGGER.debug("[DEBUG] Registering commands with config settings:");
        LifestealFabric.LOGGER.debug("[DEBUG] enableWithdrawCommand: " + config.isWithdrawCommandEnabled());
        LifestealFabric.LOGGER.debug("[DEBUG] enableReviveCommand: " + config.isReviveCommandEnabled());
        LifestealFabric.LOGGER.debug("[DEBUG] enableDeathBanCommand: " + config.isDeathBanCommandEnabled());
        LifestealFabric.LOGGER.debug("[DEBUG] enableTestCommand: " + config.isTestCommandEnabled());
        LifestealFabric.LOGGER.debug("[DEBUG] enableLifestealCommand: " + config.isLifestealCommandEnabled());

        // Register withdraw command if enabled
        if (config.isWithdrawCommandEnabled()) {
            LifestealFabric.LOGGER.info("[DEBUG] Registering withdraw command");
            LiteralCommandNode<ServerCommandSource> withdraw = CommandManager
                    .literal("withdraw")
                    .build();

            CommandNode<ServerCommandSource> amount = CommandManager
                    .argument("amount", IntegerArgumentType.integer(1))
                    .executes(ModCommandFunctions::withdraw)
                    .build();

            dispatcher.getRoot().addChild(withdraw);
            withdraw.addChild(amount);
        } else {
            LifestealFabric.LOGGER.debug("[DEBUG] Withdraw command is disabled, skipping registration");
        }

        // Register revive command if enabled
        if (config.isReviveCommandEnabled()) {
            LifestealFabric.LOGGER.debug("[DEBUG] Registering revive command");
            LiteralCommandNode<ServerCommandSource> revive = CommandManager
                    .literal("revive")
                    .requires(source -> source.getPermissions().hasPermission(DefaultPermissions.ADMINS))
                    .executes(ModCommandFunctions::revive)
                    .build();

            CommandNode<ServerCommandSource> revivePlayer = CommandManager
                    .argument("player", com.mojang.brigadier.arguments.StringArgumentType.word())
                    .executes(ModCommandFunctions::revivePlayer)
                    .build();

            dispatcher.getRoot().addChild(revive);
            revive.addChild(revivePlayer);
        } else {
            LifestealFabric.LOGGER.debug("[DEBUG] Revive command is disabled, skipping registration");
        }

        // Register deathban command if enabled
        if (config.isDeathBanCommandEnabled()) {
            LifestealFabric.LOGGER.debug("[DEBUG] Registering deathban command");
            LiteralCommandNode<ServerCommandSource> deathBan = CommandManager
                    .literal("deathban")
                    .requires(source -> source.getPermissions().hasPermission(DefaultPermissions.ADMINS))
                    .build();

            CommandNode<ServerCommandSource> deathBanPlayer = CommandManager
                    .argument("player", com.mojang.brigadier.arguments.StringArgumentType.word())
                    .executes(ModCommandFunctions::deathBan)
                    .build();

            dispatcher.getRoot().addChild(deathBan);
            deathBan.addChild(deathBanPlayer);
        } else {
            LifestealFabric.LOGGER.debug("[DEBUG] Deathban command is disabled, skipping registration");
        }

        // Register test command if enabled
        if (config.isTestCommandEnabled()) {
            LifestealFabric.LOGGER.debug("[DEBUG] Registering test command");
            LiteralCommandNode<ServerCommandSource> testingCommand = CommandManager
                    .literal("test")
                    .executes(ModCommandFunctions::testingCommand)
                    .build();

            dispatcher.getRoot().addChild(testingCommand);
        } else {
            LifestealFabric.LOGGER.debug("[DEBUG] Test command is disabled, skipping registration");
        }

        // Main /lifesteal command with subcommands (only register if enabled)
        if (config.isLifestealCommandEnabled()) {
            LifestealFabric.LOGGER.debug("[DEBUG] Registering lifesteal command");
            LiteralCommandNode<ServerCommandSource> lifesteal = CommandManager
                    .literal("lifesteal")
                    .build();

            // Config subcommand
            LiteralCommandNode<ServerCommandSource> configCommand = CommandManager
                    .literal("config")
                    .requires(source -> source.getPermissions().hasPermission(DefaultPermissions.ADMINS))
                    .build();

            LiteralCommandNode<ServerCommandSource> configReload = CommandManager
                    .literal("reload")
                    .executes(context -> {
                        LifestealServerConfig.getInstance().reloadConfig();
                        context.getSource().sendFeedback(
                            () -> Text.literal("§aLifesteal server configuration reloaded!"),
                            true
                        );
                        return 1;
                    })
                    .build();

            LiteralCommandNode<ServerCommandSource> configInfo = CommandManager
                    .literal("info")
                    .executes(context -> {
                        LifestealServerConfig serverConfig = LifestealServerConfig.getInstance();

                        context.getSource().sendFeedback(
                            () -> Text.literal("§6Lifesteal Server Configuration:"),
                            false
                        );
                        context.getSource().sendFeedback(
                            () -> Text.literal("§7Max Hearts: §f" + serverConfig.getMaxHearts()),
                            false
                        );
                        context.getSource().sendFeedback(
                            () -> Text.literal("§7Min Hearts: §f" + serverConfig.getMinHearts()),
                            false
                        );
                        context.getSource().sendFeedback(
                            () -> Text.literal("§7Revive Beacon Enabled: §f" + serverConfig.isReviveBeaconEnabled()),
                            false
                        );
                        context.getSource().sendFeedback(
                            () -> Text.literal("§7Death Penalty Enabled: §f" + serverConfig.isDeathPenaltyEnabled()),
                            false
                        );
                        context.getSource().sendFeedback(
                            () -> Text.literal("§7Revive Hearts: §f" + serverConfig.getReviveHearts()),
                            false
                        );
                        context.getSource().sendFeedback(
                            () -> Text.literal("§7Death Ban Type: §f" + serverConfig.getDeathBanType()),
                            false
                        );
                        context.getSource().sendFeedback(
                            () -> Text.literal("§7Full Heart On Use: §f" + serverConfig.isFullHeartOnUse()),
                            false
                        );
                        context.getSource().sendFeedback(
                            () -> Text.literal("§7Withdraw Full Inventory Action: §f" + serverConfig.getWithdrawFullInventoryAction()),
                            false
                        );
                        context.getSource().sendFeedback(
                            () -> Text.literal("§7Final Death Message: §f" + serverConfig.getFinalDeathMessage()),
                            false
                        );
                        context.getSource().sendFeedback(
                            () -> Text.literal("§7Final Death Sound: §f" + serverConfig.getFinalDeathSound()),
                            false
                        );
                        context.getSource().sendFeedback(
                            () -> Text.literal("§7Final Death Particle: §f" + serverConfig.getFinalDeathParticle()),
                            false
                        );
                        context.getSource().sendFeedback(
                            () -> Text.literal("§7Final Death Actions: §f" + String.join(", ", serverConfig.getFinalDeathActions())),
                            false
                        );
                        context.getSource().sendFeedback(
                            () -> Text.literal("§7Revive Cost: §f" + serverConfig.getReviveCost()),
                            false
                        );
                        context.getSource().sendFeedback(
                            () -> Text.literal("§7Revive Cooldown Seconds: §f" + serverConfig.getReviveCooldownSeconds()),
                            false
                        );
                        return 1;
                    })
                    .build();

            // Client subcommand
            LiteralCommandNode<ServerCommandSource> clientCommand = CommandManager
                    .literal("client")
                    .executes(context -> {
                        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
                            ClientSettingsManager manager = ClientSettingsManager.getInstance();
                            context.getSource().sendFeedback(
                                () -> Text.literal("§6Lifesteal Client Settings:"),
                                false
                            );
                            context.getSource().sendFeedback(
                                () -> Text.literal("§7Play Sounds: §f" + manager.shouldPlaySounds()),
                                false
                            );
                            context.getSource().sendFeedback(
                                () -> Text.literal("§7Heart Change Messages: §f" + manager.shouldShowHeartChangeMessages()),
                                false
                            );
                            context.getSource().sendFeedback(
                                () -> Text.literal("§7Revive Notifications: §f" + manager.shouldShowReviveNotifications()),
                                false
                            );
                            context.getSource().sendFeedback(
                                () -> Text.literal("§7Use commands like §e/lifesteal client sounds toggle §7to change settings"),
                                false
                            );
                        } else {
                            context.getSource().sendFeedback(
                                () -> Text.literal("§cClient settings are only available on the client side!"),
                                false
                            );
                        }
                        return 1;
                    })
                    .build();

            // Client sounds subcommand
            LiteralCommandNode<ServerCommandSource> soundsCommand = CommandManager
                    .literal("sounds")
                    .build();

            LiteralCommandNode<ServerCommandSource> soundsToggle = CommandManager
                    .literal("toggle")
                    .executes(context -> {
                        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
                            ClientSettingsManager manager = ClientSettingsManager.getInstance();
                            manager.toggleSetting("playSounds");
                            context.getSource().sendFeedback(
                                () -> Text.literal("§aPlay sounds: §f" + manager.shouldPlaySounds()),
                                false
                            );
                        } else {
                            context.getSource().sendFeedback(
                                () -> Text.literal("§cClient settings are only available on the client side!"),
                                false
                            );
                        }
                        return 1;
                    })
                    .build();

            // Client messages subcommand
            LiteralCommandNode<ServerCommandSource> messagesCommand = CommandManager
                    .literal("messages")
                    .build();

            LiteralCommandNode<ServerCommandSource> messagesToggle = CommandManager
                    .literal("toggle")
                    .executes(context -> {
                        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
                            ClientSettingsManager manager = ClientSettingsManager.getInstance();
                            manager.toggleSetting("showHeartChangeMessages");
                            context.getSource().sendFeedback(
                                () -> Text.literal("§aHeart change messages: §f" + manager.shouldShowHeartChangeMessages()),
                                false
                            );
                        } else {
                            context.getSource().sendFeedback(
                                () -> Text.literal("§cClient settings are only available on the client side!"),
                                false
                            );
                        }
                        return 1;
                    })
                    .build();

            // Client notifications subcommand
            LiteralCommandNode<ServerCommandSource> notificationsCommand = CommandManager
                    .literal("notifications")
                    .build();

            LiteralCommandNode<ServerCommandSource> notificationsToggle = CommandManager
                    .literal("toggle")
                    .executes(context -> {
                        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
                            ClientSettingsManager manager = ClientSettingsManager.getInstance();
                            manager.toggleSetting("showReviveNotifications");
                            context.getSource().sendFeedback(
                                () -> Text.literal("§aRevive notifications: §f" + manager.shouldShowReviveNotifications()),
                                false
                            );
                        } else {
                            context.getSource().sendFeedback(
                                () -> Text.literal("§cClient settings are only available on the client side!"),
                                false
                            );
                        }
                        return 1;
                    })
                    .build();

            // Recipes subcommand
            LiteralCommandNode<ServerCommandSource> recipesCommand = CommandManager
                    .literal("recipes")
                    .executes(RecipeDisplayFunctions::displayRecipes)
                    .build();

            // Register main /lifesteal command
            dispatcher.getRoot().addChild(lifesteal);


            // Health subcommand
            LiteralCommandNode<ServerCommandSource> healthCommand = CommandManager.literal("hearts")
                    .requires(source -> source.getPermissions().hasPermission(DefaultPermissions.ADMINS)) // only ops
                    .build();

            dispatcher.getRoot().addChild(healthCommand);

// /lifesteal hearts set <player> <amount>
            LiteralCommandNode<ServerCommandSource> setCommand = CommandManager.literal("set").build();
            CommandNode<ServerCommandSource> setPlayerArg = CommandManager.argument("player", com.mojang.brigadier.arguments.StringArgumentType.word())
                    .then(CommandManager.argument("amount", IntegerArgumentType.integer(1))
                            .executes(context -> {
                                String playerName = com.mojang.brigadier.arguments.StringArgumentType.getString(context, "player");
                                int amount = IntegerArgumentType.getInteger(context, "amount");
                                return ModCommandFunctions.setPlayerMaxHealth(context.getSource(), playerName, amount);
                            })
                    ).build();
            setCommand.addChild(setPlayerArg);

            LiteralCommandNode<ServerCommandSource> resetCommand = CommandManager.literal("reset").build();
            CommandNode<ServerCommandSource> resetPlayerArg = CommandManager.argument("player", com.mojang.brigadier.arguments.StringArgumentType.word())
                    .executes(context -> {
                        String playerName = com.mojang.brigadier.arguments.StringArgumentType.getString(context, "player");
                        return ModCommandFunctions.resetPlayerMaxHealth(context.getSource(), playerName);
                    })
                    .build();
            resetCommand.addChild(resetPlayerArg);


// /lifesteal hearts setall <amount>
            LiteralCommandNode<ServerCommandSource> setAllCommand = CommandManager.literal("setall")
                    .then(CommandManager.argument("amount", IntegerArgumentType.integer(1))
                            .executes(context -> {
                                int amount = IntegerArgumentType.getInteger(context, "amount");
                                return ModCommandFunctions.setAllPlayersHealth(context.getSource(), amount);
                            })
                    )
                    .build();

// /lifesteal hearts resetall
            LiteralCommandNode<ServerCommandSource> resetAllCommand = CommandManager.literal("resetall")
                    .executes(context -> ModCommandFunctions.resetAllPlayersHealth(context.getSource()))
                    .build();

            // /lifesteal health get <player>
            LiteralCommandNode<ServerCommandSource> getCommand = CommandManager.literal("get").build();
            CommandNode<ServerCommandSource> getPlayerArg = CommandManager.argument("player", com.mojang.brigadier.arguments.StringArgumentType.word())
                    .executes(context -> {
                        String playerName = com.mojang.brigadier.arguments.StringArgumentType.getString(context, "player");
                        return ModCommandFunctions.getPlayerHealth(context.getSource(), playerName);
                    })
                    .build();
            getCommand.addChild(getPlayerArg);

// /lifesteal health getall
            LiteralCommandNode<ServerCommandSource> getAllCommand = CommandManager.literal("getall")
                    .executes(context -> ModCommandFunctions.getAllPlayersHealth(context.getSource()))
                    .build();

// Attach subcommands
            healthCommand.addChild(getCommand);
            healthCommand.addChild(getAllCommand);


// Attach subcommands
            healthCommand.addChild(setCommand);
            healthCommand.addChild(resetCommand);
            healthCommand.addChild(setAllCommand);
            healthCommand.addChild(resetAllCommand);

// Attach to /lifesteal
            dispatcher.getRoot().getChild("lifesteal").addChild(healthCommand);


            // Add subcommands to /lifesteal
            lifesteal.addChild(configCommand);
            configCommand.addChild(configReload);
            configCommand.addChild(configInfo);

            lifesteal.addChild(clientCommand);
            clientCommand.addChild(soundsCommand);
            soundsCommand.addChild(soundsToggle);
            clientCommand.addChild(messagesCommand);
            messagesCommand.addChild(messagesToggle);
            clientCommand.addChild(notificationsCommand);
            notificationsCommand.addChild(notificationsToggle);

            lifesteal.addChild(recipesCommand);
        } else {
            LifestealFabric.LOGGER.debug("[DEBUG] Lifesteal command is disabled, skipping registration");
        }
    }
}