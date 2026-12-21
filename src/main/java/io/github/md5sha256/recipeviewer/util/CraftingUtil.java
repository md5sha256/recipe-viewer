package io.github.md5sha256.recipeviewer.util;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class CraftingUtil {

    public static void setCraftingSlot(Inventory inventory, int slot, ItemStack item) {
        inventory.setItem(slot + 1, item);
    }

    public static void setCraftingSlot(Inventory inventory, int row, int col, ItemStack item) {
        setCraftingSlot(inventory, row * 3 + col, item);
    }

    public static void setOutputSlot(Inventory inventory, ItemStack itemStack) {
        inventory.setItem(0, itemStack);
    }

    /**
     * Sizes an ingredient for display. The item is returned unchanged if its amount is not known.
     */
    public static ItemStack withIngredientAmount(ItemStack item, List<Integer> amounts, int index) {
        return index < amounts.size() ? item.asQuantity(amounts.get(index)) : item;
    }

}
