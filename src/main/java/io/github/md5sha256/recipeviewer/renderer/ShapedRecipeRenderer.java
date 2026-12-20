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
import org.bukkit.inventory.ShapedRecipe;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class ShapedRecipeRenderer implements RecipeRenderer<ShapedRecipe> {

    private final NexoFeature nexoFeature;

    public ShapedRecipeRenderer(@Nonnull NexoFeature nexoFeature) {
        this.nexoFeature = nexoFeature;
    }

    @Override
    @Nonnull
    public InventoryHolder renderRecipe(
            @Nonnull Server server,
            @Nonnull ShapedRecipe recipe
    ) {
        List<Integer> amounts = this.nexoFeature.getIngredientAmounts(recipe.getKey());
        Function<InventoryHolder, Inventory> func = holder -> {
            Inventory inventory = server.createInventory(holder, InventoryType.WORKBENCH);
            String[] shape = recipe.getShape();
            Map<Character, RecipeChoice> choiceMap = recipe.getChoiceMap();
            CraftingUtil.setOutputSlot(inventory, recipe.getResult());
            // Count ingredients instead of using the slot position, because the server trims empty
            // rows and columns from the shape and Nexo does not
            int ingredientIndex = 0;
            for (int row = 0; row < shape.length; row++) {
                char[] rowChars = shape[row].toCharArray();
                for (int col = 0; col < rowChars.length; col++) {
                    RecipeChoice choice = choiceMap.get(rowChars[col]);
                    if (choice == null) {
                        continue;
                    }
                    ItemStack item = RecipeChoiceUtil.getDisplayItem(choice);
                    CraftingUtil.setCraftingSlot(inventory,
                            row,
                            col,
                            CraftingUtil.withIngredientAmount(item, amounts, ingredientIndex));
                    ingredientIndex++;
                }
            }
            return inventory;
        };
        return new RecipeView(func);
    }


}
