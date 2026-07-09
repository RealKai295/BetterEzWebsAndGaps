package org.kai295.betterEzWebsAndGaps;

import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;
import org.kai295.betterEzWebsAndGaps.command.BewagCommand;
import org.kai295.betterEzWebsAndGaps.config.RecipeConfig;
import org.kai295.betterEzWebsAndGaps.listener.GuiListener;
import org.kai295.betterEzWebsAndGaps.recipe.RecipeManager;

public final class BetterEzWebsAndGaps extends JavaPlugin {

    private static BetterEzWebsAndGaps instance;
    private NamespacedKey recipeKey;
    private RecipeConfig recipeConfig;
    private RecipeManager recipeManager;
    private GuiListener guiListener;

    @Override
    public void onEnable() {
        instance = this;
        recipeKey = new NamespacedKey(this, "recipe_id");

        recipeConfig = new RecipeConfig(this);
        recipeConfig.load();

        recipeManager = new RecipeManager(this);
        recipeManager.registerAll(recipeConfig.getRecipes());

        guiListener = new GuiListener(recipeConfig, recipeManager);
        getServer().getPluginManager().registerEvents(guiListener, this);

        BewagCommand bewagCommand = new BewagCommand(recipeConfig, recipeManager, guiListener);
        getCommand("bewag").setExecutor(bewagCommand);
        getCommand("bewag").setTabCompleter(bewagCommand);

        getLogger().info("BetterEzWebsAndGaps enabled with " + recipeConfig.getRecipes().size() + " recipes.");
    }

    @Override
    public void onDisable() {
        if (recipeManager != null) {
            recipeManager.unregisterAll();
        }
        getLogger().info("BetterEzWebsAndGaps disabled.");
    }

    public static BetterEzWebsAndGaps getInstance() {
        return instance;
    }

    public NamespacedKey getRecipeKey() {
        return recipeKey;
    }

    public RecipeConfig getRecipeConfig() {
        return recipeConfig;
    }

    public RecipeManager getRecipeManager() {
        return recipeManager;
    }
}
