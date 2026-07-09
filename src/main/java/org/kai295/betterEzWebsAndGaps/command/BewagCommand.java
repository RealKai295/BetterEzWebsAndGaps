package org.kai295.betterEzWebsAndGaps.command;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.kai295.betterEzWebsAndGaps.config.RecipeConfig;
import org.kai295.betterEzWebsAndGaps.gui.RecipeEditorGui;
import org.kai295.betterEzWebsAndGaps.gui.RecipeListGui;
import org.kai295.betterEzWebsAndGaps.listener.GuiListener;
import org.kai295.betterEzWebsAndGaps.model.CustomRecipe;
import org.kai295.betterEzWebsAndGaps.recipe.RecipeManager;

import java.util.ArrayList;
import java.util.List;

public class BewagCommand implements CommandExecutor, TabCompleter {

    private final RecipeConfig recipeConfig;
    private final RecipeManager recipeManager;
    private final GuiListener guiListener;

    public BewagCommand(RecipeConfig recipeConfig, RecipeManager recipeManager, GuiListener guiListener) {
        this.recipeConfig = recipeConfig;
        this.recipeManager = recipeManager;
        this.guiListener = guiListener;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(Component.text("This command can only be used in-game.", NamedTextColor.RED));
                return true;
            }
            if (!player.hasPermission("betterezwebsandgaps.use")) {
                player.sendMessage(Component.text("You do not have permission to use this command.", NamedTextColor.RED));
                return true;
            }
            if (!player.hasPermission("betterezwebsandgaps.edit")) {
                player.sendMessage(Component.text("You do not have permission to edit recipes.", NamedTextColor.RED));
                return true;
            }
            RecipeListGui.open(player, recipeConfig.getRecipes());
            return true;
        }

        String subCommand = args[0].toLowerCase();
        switch (subCommand) {
            case "edit" -> handleEdit(sender, args);
            case "reload" -> handleReload(sender);
            case "list" -> handleList(sender);
            default -> sendUsage(sender);
        }
        return true;
    }

    private void handleEdit(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("This command can only be used in-game.", NamedTextColor.RED));
            return;
        }
        if (!player.hasPermission("betterezwebsandgaps.edit")) {
            player.sendMessage(Component.text("You do not have permission to edit recipes.", NamedTextColor.RED));
            return;
        }

        if (args.length < 2) {
            RecipeListGui.open(player, recipeConfig.getRecipes());
            return;
        }

        String recipeId = args[1].toLowerCase();
        CustomRecipe recipe = recipeConfig.getRecipe(recipeId);
        if (recipe == null) {
            player.sendMessage(Component.text("Unknown recipe: " + recipeId, NamedTextColor.RED));
            return;
        }

        guiListener.trackEditing(player, recipeId);
        RecipeEditorGui.open(player, recipe);
    }

    private void handleReload(CommandSender sender) {
        if (!sender.hasPermission("betterezwebsandgaps.reload")) {
            sender.sendMessage(Component.text("You do not have permission to reload.", NamedTextColor.RED));
            return;
        }

        recipeConfig.load();
        recipeManager.registerAll(recipeConfig.getRecipes());
        sender.sendMessage(Component.text("Recipes reloaded from config.", NamedTextColor.GREEN));
    }

    private void handleList(CommandSender sender) {
        sender.sendMessage(Component.text("Configured recipes:", NamedTextColor.GOLD));
        for (CustomRecipe recipe : recipeConfig.getRecipes().values()) {
            String status = recipe.isEnabled() ? "enabled" : "disabled";
            sender.sendMessage(Component.text(" - " + recipe.getId() + " (" + status + ")", NamedTextColor.YELLOW));
        }
    }

    private void sendUsage(CommandSender sender) {
        sender.sendMessage(Component.text("Usage:", NamedTextColor.GOLD));
        sender.sendMessage(Component.text(" /bewag - Open recipe editor", NamedTextColor.YELLOW));
        sender.sendMessage(Component.text(" /bewag edit <recipe> - Edit a specific recipe", NamedTextColor.YELLOW));
        sender.sendMessage(Component.text(" /bewag reload - Reload recipes from config", NamedTextColor.YELLOW));
        sender.sendMessage(Component.text(" /bewag list - List all recipes", NamedTextColor.YELLOW));
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String alias, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            if (sender.hasPermission("betterezwebsandgaps.edit")) {
                completions.add("edit");
            }
            if (sender.hasPermission("betterezwebsandgaps.reload")) {
                completions.add("reload");
            }
            completions.add("list");

            String input = args[0].toLowerCase();
            return completions.stream().filter(value -> value.startsWith(input)).toList();
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("edit")
                && sender.hasPermission("betterezwebsandgaps.edit")) {
            String input = args[1].toLowerCase();
            return recipeConfig.getRecipes().keySet().stream()
                    .filter(id -> id.startsWith(input))
                    .toList();
        }

        return completions;
    }
}
