package org.kai295.betterEzWebsAndGaps.listener;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.kai295.betterEzWebsAndGaps.config.RecipeConfig;
import org.kai295.betterEzWebsAndGaps.gui.RecipeEditorGui;
import org.kai295.betterEzWebsAndGaps.gui.RecipeListGui;
import org.kai295.betterEzWebsAndGaps.model.CustomRecipe;
import org.kai295.betterEzWebsAndGaps.recipe.RecipeManager;

import java.util.HashMap;
import java.util.Map;

public class GuiListener implements Listener {

    private final RecipeConfig recipeConfig;
    private final RecipeManager recipeManager;
    private final Map<Player, String> editingRecipes = new HashMap<>();

    public GuiListener(RecipeConfig recipeConfig, RecipeManager recipeManager) {
        this.recipeConfig = recipeConfig;
        this.recipeManager = recipeManager;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        Inventory topInventory = event.getView().getTopInventory();
        String title = getPlainTitle(event.getView().title());

        if (RecipeListGui.isListInventory(title)) {
            event.setCancelled(true);
            if (event.getClickedInventory() != topInventory) {
                return;
            }

            ItemStack clicked = event.getCurrentItem();
            if (clicked == null || clicked.getType().isAir()) {
                return;
            }

            String recipeId = RecipeListGui.getRecipeId(clicked);
            if (recipeId == null) {
                return;
            }

            CustomRecipe recipe = recipeConfig.getRecipe(recipeId);
            if (recipe != null) {
                editingRecipes.put(player, recipeId);
                RecipeEditorGui.open(player, recipe);
            }
            return;
        }

        if (!RecipeEditorGui.isEditorInventory(title)) {
            return;
        }

        int rawSlot = event.getRawSlot();
        if (rawSlot < topInventory.getSize()) {
            if (rawSlot == RecipeEditorGui.SAVE_SLOT) {
                event.setCancelled(true);
                saveRecipe(player, topInventory, title);
                return;
            }

            if (rawSlot == RecipeEditorGui.CANCEL_SLOT) {
                event.setCancelled(true);
                player.closeInventory();
                player.sendMessage(Component.text("Recipe editing cancelled.", NamedTextColor.YELLOW));
                editingRecipes.remove(player);
                return;
            }

            if (!RecipeEditorGui.isInteractiveSlot(rawSlot)) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        String title = getPlainTitle(event.getView().title());

        if (RecipeListGui.isListInventory(title)) {
            event.setCancelled(true);
            return;
        }

        if (!RecipeEditorGui.isEditorInventory(title)) {
            return;
        }

        for (int slot : event.getRawSlots()) {
            if (slot < event.getView().getTopInventory().getSize()
                    && !RecipeEditorGui.isInteractiveSlot(slot)) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }

        String title = getPlainTitle(event.getView().title());
        if (RecipeEditorGui.isEditorInventory(title)) {
            editingRecipes.remove(player);
        }
    }

    private void saveRecipe(Player player, Inventory inventory, String title) {
        String recipeId = editingRecipes.get(player);
        if (recipeId == null) {
            recipeId = RecipeEditorGui.getRecipeIdFromTitle(title);
        }
        if (recipeId == null) {
            player.sendMessage(Component.text("Could not determine which recipe to save.", NamedTextColor.RED));
            return;
        }

        CustomRecipe existing = recipeConfig.getRecipe(recipeId);
        if (existing == null) {
            player.sendMessage(Component.text("Recipe not found: " + recipeId, NamedTextColor.RED));
            return;
        }

        ItemStack[][] grid = new ItemStack[3][3];
        for (int index = 0; index < RecipeEditorGui.CRAFTING_SLOTS.length; index++) {
            int row = index / 3;
            int col = index % 3;
            ItemStack item = inventory.getItem(RecipeEditorGui.CRAFTING_SLOTS[index]);
            grid[row][col] = item;
        }

        ItemStack resultItem = inventory.getItem(RecipeEditorGui.RESULT_SLOT);
        if (resultItem == null || resultItem.getType().isAir()) {
            player.sendMessage(Component.text("Place a result item before saving.", NamedTextColor.RED));
            return;
        }

        CustomRecipe updated = CustomRecipe.fromGrid(
                recipeId,
                resultItem.getType(),
                Math.max(1, resultItem.getAmount()),
                grid
        );
        updated.setEnabled(existing.isEnabled());

        recipeConfig.setRecipe(updated);
        recipeConfig.save();
        recipeManager.registerAll(recipeConfig.getRecipes());

        player.closeInventory();
        editingRecipes.remove(player);
        player.sendMessage(Component.text("Recipe saved: " + recipeId, NamedTextColor.GREEN));
    }

    public void trackEditing(Player player, String recipeId) {
        editingRecipes.put(player, recipeId);
    }

    private String getPlainTitle(Component title) {
        return net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText()
                .serialize(title);
    }
}
