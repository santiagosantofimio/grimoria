package io.github.santiagosantofimio.grimoria.recipe;

import com.google.gson.JsonObject;
import io.github.santiagosantofimio.grimoria.ModContent;
import io.github.santiagosantofimio.grimoria.item.StackData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;

public class TomeRecipe extends ShapelessRecipe {

    public TomeRecipe(ShapelessRecipe base, String group, ItemStack result) {
        super(base.getId(), group, result, base.getIngredients());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModContent.TOME_RECIPE.get();
    }

    public static class Serializer extends ShapelessRecipe.Serializer {

        @Override
        public ShapelessRecipe fromJson(ResourceLocation id, JsonObject json) {
            ShapelessRecipe base = RecipeSerializer.SHAPELESS_RECIPE.fromJson(id, json);
            ItemStack result = base.getResultItem().copy();
            StackData.setTomeSpell(result, GsonHelper.getAsString(json, "spell"));
            return new TomeRecipe(base, GsonHelper.getAsString(json, "group", ""), result);
        }

        @Override
        public ShapelessRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            return RecipeSerializer.SHAPELESS_RECIPE.fromNetwork(id, buffer);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, ShapelessRecipe recipe) {
            RecipeSerializer.SHAPELESS_RECIPE.toNetwork(buffer, recipe);
        }
    }
}
