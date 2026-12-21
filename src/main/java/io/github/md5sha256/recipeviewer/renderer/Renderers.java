package io.github.md5sha256.recipeviewer.renderer;

import com.github.stefvanschie.inventoryframework.gui.type.util.Gui;
import io.github.md5sha256.recipeviewer.util.RecipeView;
import org.bukkit.Keyed;
import org.bukkit.Server;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.Recipe;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class Renderers {

    private final List<RenderMeta> renderers = new ArrayList<>();

    public <T> Renderers registerRenderer(
            @Nonnull Class<T> recipeClass,
            @Nonnull RecipeRenderer<T> renderer
    ) {
        this.renderers.add(new RenderMeta(recipeClass, renderer));
        return this;
    }

    public boolean tryRenderRecipe(@Nonnull Server server,
                                   @Nonnull HumanEntity player,
                                   @Nonnull Object recipe) {
        return tryRenderRecipe(server, player, recipe, null);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public boolean tryRenderRecipe(@Nonnull Server server,
                                   @Nonnull HumanEntity player,
                                   @Nonnull Object recipe,
                                   @Nullable Gui returnGui) {
        Object currentRecipe = getCurrentRecipe(server, recipe);
        for (RenderMeta meta : renderers) {
            if (meta.recipeClass().isInstance(currentRecipe)) {
                RecipeRenderer erasedRenderer = meta.renderer();
                InventoryHolder holder = erasedRenderer.renderRecipe(server, currentRecipe);
                if (returnGui != null && holder instanceof RecipeView recipeView) {
                    recipeView.setReturnGui(returnGui);
                }
                player.openInventory(holder.getInventory());
                return true;
            }
        }
        return false;
    }

    /**
     * Categories hold on to the recipes they were loaded with, which go stale when another plugin
     * reloads its recipes. Falls back to the given recipe if the server no longer has it.
     */
    @Nonnull
    private Object getCurrentRecipe(@Nonnull Server server, @Nonnull Object recipe) {
        if (recipe instanceof Recipe && recipe instanceof Keyed keyed) {
            Recipe current = server.getRecipe(keyed.getKey());
            if (current != null) {
                return current;
            }
        }
        return recipe;
    }

    private record RenderMeta(@Nonnull Class<?> recipeClass, @Nonnull RecipeRenderer<?> renderer) {

    }

}
