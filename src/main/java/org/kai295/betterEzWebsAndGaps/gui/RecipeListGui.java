package org.kai295.betterEzWebsAndGaps.gui;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.kai295.betterEzWebsAndGaps.BetterEzWebsAndGaps;
import org.kai295.betterEzWebsAndGaps.model.CustomRecipe;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class RecipeListGui {

    public static final String TITLE = "BetterEzWebsAndGaps";

    private RecipeListGui() {
    }

    public static Inventory create(Map<String, CustomRecipe> recipes) {
        Inventory inventory = Bukkit.createInventory(null, 27, Component.text(TITLE));

        ItemStack border = createBorderItem();
        for (int slot = 0; slot < 27; slot++) {
            inventory.setItem(slot, border);
        }

        int[] recipeSlots = {11, 13, 15};
        int index = 0;
        for (CustomRecipe recipe : recipes.values()) {
            if (index >= recipeSlots.length) {
                break;
            }
            inventory.setItem(recipeSlots[index], createRecipeButton(recipe));
            index++;
        }

        return inventory;
    }

    public static void open(Player player, Map<String, CustomRecipe> recipes) {
        player.openInventory(create(recipes));
    }

    public static boolean isListInventory(String title) {
        return TITLE.equals(title);
    }

    private static ItemStack createBorderItem() {
        ItemStack item = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(" "));
        item.setItemMeta(meta);
        return item;
    }

    private static ItemStack createRecipeButton(CustomRecipe recipe) {
        ItemStack item = recipe.createResultStack();
        ItemMeta meta = item.getItemMeta();

        String displayName = recipe.getId().replace('_', ' ');
        displayName = Character.toUpperCase(displayName.charAt(0)) + displayName.substring(1);

        meta.displayName(Component.text(displayName, NamedTextColor.GOLD)
                .decoration(TextDecoration.ITALIC, false));

        List<Component> lore = new ArrayList<>();
        lore.add(Component.text("Click to edit this recipe", NamedTextColor.GRAY)
                .decoration(TextDecoration.ITALIC, false));
        lore.add(Component.empty());
        lore.add(Component.text("Result: " + recipe.getResult().name(), NamedTextColor.YELLOW)
                .decoration(TextDecoration.ITALIC, false));
        lore.add(Component.text("Status: " + (recipe.isEnabled() ? "Enabled" : "Disabled"), NamedTextColor.AQUA)
                .decoration(TextDecoration.ITALIC, false));

        meta.lore(lore);
        meta.getPersistentDataContainer().set(
                BetterEzWebsAndGaps.getInstance().getRecipeKey(),
                PersistentDataType.STRING,
                recipe.getId()
        );
        item.setItemMeta(meta);
        return item;
    }

    public static String getRecipeId(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return null;
        }
        return item.getItemMeta().getPersistentDataContainer().get(
                BetterEzWebsAndGaps.getInstance().getRecipeKey(),
                PersistentDataType.STRING
        );
    }
}
