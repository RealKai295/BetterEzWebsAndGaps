package org.kai295.betterEzWebsAndGaps.model;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CustomRecipe {

    private final String id;
    private boolean enabled;
    private Material result;
    private int resultAmount;
    private List<String> shape;
    private Map<Character, Material> ingredients;

    public CustomRecipe(String id) {
        this.id = id;
        this.enabled = true;
        this.result = Material.AIR;
        this.resultAmount = 1;
        this.shape = new ArrayList<>();
        this.ingredients = new LinkedHashMap<>();
    }

    public CustomRecipe(String id, boolean enabled, Material result, int resultAmount,
                        List<String> shape, Map<Character, Material> ingredients) {
        this.id = id;
        this.enabled = enabled;
        this.result = result;
        this.resultAmount = resultAmount;
        this.shape = new ArrayList<>(shape);
        this.ingredients = new LinkedHashMap<>(ingredients);
    }

    public String getId() {
        return id;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Material getResult() {
        return result;
    }

    public void setResult(Material result) {
        this.result = result;
    }

    public int getResultAmount() {
        return resultAmount;
    }

    public void setResultAmount(int resultAmount) {
        this.resultAmount = resultAmount;
    }

    public List<String> getShape() {
        return shape;
    }

    public void setShape(List<String> shape) {
        this.shape = new ArrayList<>(shape);
    }

    public Map<Character, Material> getIngredients() {
        return ingredients;
    }

    public void setIngredients(Map<Character, Material> ingredients) {
        this.ingredients = new LinkedHashMap<>(ingredients);
    }

    public ItemStack createResultStack() {
        return new ItemStack(result, resultAmount);
    }

    public static CustomRecipe fromGrid(String id, Material result, int resultAmount, ItemStack[][] grid) {
        Map<Material, Character> materialKeys = new LinkedHashMap<>();
        char nextKey = 'A';
        List<String> shape = new ArrayList<>();
        Map<Character, Material> ingredients = new LinkedHashMap<>();

        for (int row = 0; row < 3; row++) {
            StringBuilder line = new StringBuilder();
            for (int col = 0; col < 3; col++) {
                ItemStack item = grid[row][col];
                if (item == null || item.getType().isAir()) {
                    line.append(' ');
                    continue;
                }

                Material material = item.getType();
                Character key = materialKeys.get(material);
                if (key == null) {
                    key = nextKey++;
                    materialKeys.put(material, key);
                    ingredients.put(key, material);
                }
                line.append(key);
            }
            shape.add(line.toString());
        }

        return new CustomRecipe(id, true, result, resultAmount, shape, ingredients);
    }

    public ItemStack[][] toGrid() {
        ItemStack[][] grid = new ItemStack[3][3];
        for (int row = 0; row < 3; row++) {
            String line = row < shape.size() ? shape.get(row) : "   ";
            for (int col = 0; col < 3; col++) {
                char symbol = col < line.length() ? line.charAt(col) : ' ';
                if (symbol == ' ') {
                    grid[row][col] = null;
                } else {
                    Material material = ingredients.get(symbol);
                    grid[row][col] = material != null ? new ItemStack(material) : null;
                }
            }
        }
        return grid;
    }
}
