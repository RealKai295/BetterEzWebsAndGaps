package org.kai295.betterEzWebsAndGaps.recipe;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.plugin.java.JavaPlugin;
import org.kai295.betterEzWebsAndGaps.model.CustomRecipe;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RecipeManager {

    private final JavaPlugin plugin;
    private final List<NamespacedKey> registeredKeys = new ArrayList<>();

    public RecipeManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void registerAll(Map<String, CustomRecipe> recipes) {
        unregisterAll();

        for (CustomRecipe recipe : recipes.values()) {
            if (!recipe.isEnabled()) {
                continue;
            }
            register(recipe);
        }
    }

    public void register(CustomRecipe recipe) {
        if (recipe.getResult() == null || recipe.getResult().isAir()) {
            plugin.getLogger().warning("Skipping recipe '" + recipe.getId() + "': invalid result.");
            return;
        }

        List<String> shape = recipe.getShape();
        if (shape.size() != 3) {
            plugin.getLogger().warning("Skipping recipe '" + recipe.getId() + "': shape must have 3 rows.");
            return;
        }

        NamespacedKey key = new NamespacedKey(plugin, recipe.getId());
        ItemStack result = recipe.createResultStack();
        ShapedRecipe shapedRecipe = new ShapedRecipe(key, result);
        shapedRecipe.shape(
                shape.get(0),
                shape.get(1),
                shape.get(2)
        );

        for (Map.Entry<Character, org.bukkit.Material> entry : recipe.getIngredients().entrySet()) {
            shapedRecipe.setIngredient(entry.getKey(), entry.getValue());
        }

        Bukkit.addRecipe(shapedRecipe);
        registeredKeys.add(key);
    }

    public void unregisterAll() {
        for (NamespacedKey key : registeredKeys) {
            Bukkit.removeRecipe(key);
        }
        registeredKeys.clear();
    }
}
