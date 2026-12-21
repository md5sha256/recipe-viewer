package io.github.md5sha256.recipeviewer.renderer;

import io.github.md5sha256.recipeviewer.NexoFeature;
import io.github.md5sha256.recipeviewer.util.CraftingUtil;
import io.github.md5sha256.recipeviewer.util.RecipeChoiceUtil;
import io.github.md5sha256.recipeviewer.util.RecipeView;
import org.bukkit.Server;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapelessRecipe;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.function.Function;

public class ShapelessRecipeRenderer implements RecipeRenderer<ShapelessRecipe> {

    private final NexoFeature nexoFeature;

    public ShapelessRecipeRenderer(@Nonnull NexoFeature nexoFeature) {
        this.nexoFeature = nexoFeature;
    }

    @Override
    @Nonnull
    public InventoryHolder renderRecipe(@NotNull Server server, @NotNull ShapelessRecipe recipe) {
        List<RecipeChoice> choices = recipe.getChoiceList();
        List<Integer> amounts = this.nexoFeature.getIngredientAmounts(recipe.getKey());

        Function<InventoryHolder, Inventory> func = holder -> {
            Inventory inventory = server.createInventory(holder, InventoryType.WORKBENCH);
            CraftingUtil.setOutputSlot(inventory, recipe.getResult());
            for (int index = 0; index < choices.size(); index++) {
                RecipeChoice choice = choices.get(index);
                ItemStack item = RecipeChoiceUtil.getDisplayItem(choice);
                CraftingUtil.setCraftingSlot(inventory,
                        index,
                        CraftingUtil.withIngredientAmount(item, amounts, index));
            }
            return inventory;
        };
        return new RecipeView(func);
    }
}
