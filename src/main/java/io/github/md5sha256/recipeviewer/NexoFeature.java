package io.github.md5sha256.recipeviewer;

import com.nexomc.nexo.api.NexoItems;
import com.nexomc.nexo.items.ItemBuilder;
import com.nexomc.nexo.recipes.CustomRecipe;
import com.nexomc.nexo.recipes.RecipeIngredient;
import com.nexomc.nexo.recipes.RecipesManager;
import net.kyori.adventure.key.Key;
import org.bukkit.Server;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;
import java.util.Objects;

public class NexoFeature {

    private final NexoItemProvider reflectionInfo;

    public NexoFeature(@Nonnull Server server) {
        PluginManager pluginManager = server.getPluginManager();
        if (!pluginManager.isPluginEnabled("Nexo")) {
            this.reflectionInfo = null;
        } else {
            Plugin nexoPlugin = pluginManager.getPlugin("Nexo");
            if (nexoPlugin == null) {
                this.reflectionInfo = null;
            } else {
                this.reflectionInfo = new NexoCompat();
            }
        }
    }

    public boolean isDisabled() {
        return this.reflectionInfo == null;
    }

    @Nullable
    public ItemStack getItemFromId(@Nonnull String id) {
        if (this.reflectionInfo == null) {
            return null;
        }
        return this.reflectionInfo.getItemStack(id);
    }

    @Nullable
    public String getIdFromItem(@Nonnull ItemStack itemStack) {
        if (this.reflectionInfo == null) {
            return null;
        }
        return this.reflectionInfo.getIdFromItem(itemStack);
    }

    /**
     * Gets the amount Nexo requires of each ingredient in a crafting recipe. Nexo keeps these
     * amounts to itself: the recipe it registers with the server only ever asks for one of each.
     *
     * @param recipeKey the key of the recipe
     * @return the amounts in reading order, skipping empty slots. Empty if the recipe is not from
     * Nexo, or if the installed version of Nexo does not expose ingredient amounts.
     */
    @Nonnull
    public List<Integer> getIngredientAmounts(@Nonnull Key recipeKey) {
        if (this.reflectionInfo == null) {
            return List.of();
        }
        try {
            return this.reflectionInfo.getIngredientAmounts(recipeKey);
        } catch (LinkageError ex) {
            // Older versions of Nexo do not have this API
            return List.of();
        }
    }

    private interface NexoItemProvider {
        @Nullable ItemStack getItemStack(@Nonnull String nexoId);

        @Nullable String getIdFromItem(@Nonnull ItemStack itemStack);

        @Nonnull List<Integer> getIngredientAmounts(@Nonnull Key recipeKey);
    }


    private static class NexoCompat implements NexoItemProvider {

        @Nullable
        public ItemStack getItemStack(@Nonnull String nexoId) {
            ItemBuilder builder = NexoItems.itemFromId(nexoId);
            if (builder == null) {
                return null;
            }
            return builder.getFinalItemStack();
        }

        @Nullable
        public String getIdFromItem(@Nonnull ItemStack itemStack) {
            return NexoItems.idFromItem(itemStack);
        }

        @Nonnull
        public List<Integer> getIngredientAmounts(@Nonnull Key recipeKey) {
            CustomRecipe recipe = RecipesManager.INSTANCE.getRecipe(recipeKey);
            if (recipe == null) {
                return List.of();
            }
            // Nexo represents the empty slots of a shaped recipe as null
            return recipe.getIngredients().stream()
                    .filter(Objects::nonNull)
                    .map(RecipeIngredient::getAmount)
                    .toList();
        }

    }

}
