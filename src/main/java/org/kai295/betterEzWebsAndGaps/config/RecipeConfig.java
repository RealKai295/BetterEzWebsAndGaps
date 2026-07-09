package org.kai295.betterEzWebsAndGaps.config;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import org.kai295.betterEzWebsAndGaps.model.CustomRecipe;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RecipeConfig {

    private final JavaPlugin plugin;
    private final Map<String, CustomRecipe> recipes = new LinkedHashMap<>();

    public RecipeConfig(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        recipes.clear();

        FileConfiguration config = plugin.getConfig();
        ConfigurationSection recipesSection = config.getConfigurationSection("recipes");
        if (recipesSection == null) {
            return;
        }

        for (String id : recipesSection.getKeys(false)) {
            ConfigurationSection section = recipesSection.getConfigurationSection(id);
            if (section == null) {
                continue;
            }

            boolean enabled = section.getBoolean("enabled", true);
            Material result = Material.matchMaterial(section.getString("result", "AIR"));
            if (result == null) {
                result = Material.AIR;
            }
            int resultAmount = section.getInt("amount", 1);
            List<String> shape = section.getStringList("shape");

            Map<Character, Material> ingredients = new LinkedHashMap<>();
            ConfigurationSection ingredientsSection = section.getConfigurationSection("ingredients");
            if (ingredientsSection != null) {
                for (String key : ingredientsSection.getKeys(false)) {
                    if (key.length() != 1) {
                        continue;
                    }
                    Material material = Material.matchMaterial(ingredientsSection.getString(key, "AIR"));
                    if (material != null && !material.isAir()) {
                        ingredients.put(key.charAt(0), material);
                    }
                }
            }

            recipes.put(id, new CustomRecipe(id, enabled, result, resultAmount, shape, ingredients));
        }
    }

    public void save() {
        FileConfiguration config = plugin.getConfig();
        config.set("recipes", null);

        for (CustomRecipe recipe : recipes.values()) {
            String path = "recipes." + recipe.getId();
            config.set(path + ".enabled", recipe.isEnabled());
            config.set(path + ".result", recipe.getResult().name());
            config.set(path + ".amount", recipe.getResultAmount());
            config.set(path + ".shape", recipe.getShape());

            Map<String, String> ingredientMap = new HashMap<>();
            for (Map.Entry<Character, Material> entry : recipe.getIngredients().entrySet()) {
                ingredientMap.put(String.valueOf(entry.getKey()), entry.getValue().name());
            }
            config.set(path + ".ingredients", ingredientMap);
        }

        try {
            config.save(new File(plugin.getDataFolder(), "config.yml"));
        } catch (IOException exception) {
            plugin.getLogger().severe("Failed to save config.yml: " + exception.getMessage());
        }
    }

    public Map<String, CustomRecipe> getRecipes() {
        return recipes;
    }

    public CustomRecipe getRecipe(String id) {
        return recipes.get(id);
    }

    public void setRecipe(CustomRecipe recipe) {
        recipes.put(recipe.getId(), recipe);
    }
}
