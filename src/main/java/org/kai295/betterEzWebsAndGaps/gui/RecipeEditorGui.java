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
import org.kai295.betterEzWebsAndGaps.model.CustomRecipe;

import java.util.List;

public final class RecipeEditorGui {

    public static final String TITLE_PREFIX = "Edit Recipe: ";

    public static final int[] CRAFTING_SLOTS = {11, 12, 13, 20, 21, 22, 29, 30, 31};
    public static final int RESULT_SLOT = 24;
    public static final int SAVE_SLOT = 38;
    public static final int CANCEL_SLOT = 42;

    private RecipeEditorGui() {
    }

    public static Inventory create(CustomRecipe recipe) {
        Inventory inventory = Bukkit.createInventory(null, 54,
                Component.text(TITLE_PREFIX + formatName(recipe.getId())));

        ItemStack border = createBorderItem();
        for (int slot = 0; slot < 54; slot++) {
            if (!isInteractiveSlot(slot)) {
                inventory.setItem(slot, border);
            }
        }

        ItemStack[][] grid = recipe.toGrid();
        for (int index = 0; index < CRAFTING_SLOTS.length; index++) {
            int row = index / 3;
            int col = index % 3;
            ItemStack item = grid[row][col];
            if (item != null) {
                inventory.setItem(CRAFTING_SLOTS[index], item);
            }
        }

        inventory.setItem(RESULT_SLOT, recipe.createResultStack());
        inventory.setItem(SAVE_SLOT, createSaveButton());
        inventory.setItem(CANCEL_SLOT, createCancelButton());

        return inventory;
    }

    public static void open(Player player, CustomRecipe recipe) {
        player.openInventory(create(recipe));
    }

    public static boolean isEditorInventory(String title) {
        return title.startsWith(TITLE_PREFIX);
    }

    public static String getRecipeIdFromTitle(String title) {
        if (!isEditorInventory(title)) {
            return null;
        }
        String raw = title.substring(TITLE_PREFIX.length());
        return raw.toLowerCase().replace(' ', '_');
    }

    public static boolean isInteractiveSlot(int slot) {
        if (slot == SAVE_SLOT || slot == CANCEL_SLOT || slot == RESULT_SLOT) {
            return true;
        }
        for (int craftingSlot : CRAFTING_SLOTS) {
            if (slot == craftingSlot) {
                return true;
            }
        }
        return false;
    }

    public static boolean isCraftingSlot(int slot) {
        for (int craftingSlot : CRAFTING_SLOTS) {
            if (slot == craftingSlot) {
                return true;
            }
        }
        return false;
    }

    private static ItemStack createBorderItem() {
        ItemStack item = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(" "));
        item.setItemMeta(meta);
        return item;
    }

    private static ItemStack createSaveButton() {
        ItemStack item = new ItemStack(Material.LIME_STAINED_GLASS_PANE);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("Save Recipe", NamedTextColor.GREEN)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(
                Component.text("Click to save this recipe", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false)
        ));
        item.setItemMeta(meta);
        return item;
    }

    private static ItemStack createCancelButton() {
        ItemStack item = new ItemStack(Material.RED_STAINED_GLASS_PANE);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("Cancel", NamedTextColor.RED)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(
                Component.text("Discard changes and close", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false)
        ));
        item.setItemMeta(meta);
        return item;
    }

    private static String formatName(String id) {
        String[] parts = id.split("_");
        StringBuilder builder = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }
            if (!builder.isEmpty()) {
                builder.append(' ');
            }
            builder.append(Character.toUpperCase(part.charAt(0)));
            if (part.length() > 1) {
                builder.append(part.substring(1).toLowerCase());
            }
        }
        return builder.toString();
    }
}
