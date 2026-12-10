package io.github.santiagosantofimio.grimoria.recipe;

import com.google.gson.JsonObject;
import io.github.santiagosantofimio.grimoria.ModContent;
import io.github.santiagosantofimio.grimoria.item.StackData;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;

public class TomeRecipe extends ShapelessRecipe {

    public TomeRecipe(ShapelessRecipe base, ItemStack result) {
        super(base.getId(), base.getGroup(), base.category(), result, base.getIngredients());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModContent.TOME_RECIPE.get();
    }

    public static class Serializer implements RecipeSerializer<ShapelessRecipe> {

        @Override
        public ShapelessRecipe fromJson(ResourceLocation id, JsonObject json) {
            ShapelessRecipe base = RecipeSerializer.SHAPELESS_RECIPE.fromJson(id, json);
            ItemStack result = base.getResultItem(RegistryAccess.EMPTY).copy();
            StackData.setTomeSpell(result, GsonHelper.getAsString(json, "spell"));
            return new TomeRecipe(base, result);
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
