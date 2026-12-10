package io.github.santiagosantofimio.grimoria.client.guide;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.santiagosantofimio.grimoria.Constants;
import io.github.santiagosantofimio.grimoria.ModRegistries;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

final class GuideRecipes {

    record Entry(int width, List<JsonElement> cells, String resultId, int count, String tomeSpell) {

        ItemStack result() {
            ItemStack stack = new ItemStack(item(resultId), count);
            if (tomeSpell != null) {
                stack.set(ModRegistries.TOME_SPELL.get(), tomeSpell);
            }
            return stack;
        }
    }

    private static final Map<String, Optional<Entry>> CACHE = new HashMap<>();

    private GuideRecipes() {
    }

    static Optional<Entry> find(String id) {
        return CACHE.computeIfAbsent(id, GuideRecipes::load);
    }

    static ItemStack current(JsonElement ingredient, long step) {
        List<ItemStack> options = new ArrayList<>();
        collect(ingredient, options);
        return options.isEmpty() ? ItemStack.EMPTY : options.get((int) (step % options.size()));
    }

    private static void collect(JsonElement ingredient, List<ItemStack> options) {
        if (ingredient == null || ingredient.isJsonNull()) {
            return;
        }
        if (ingredient.isJsonArray()) {
            ingredient.getAsJsonArray().forEach(each -> collect(each, options));
            return;
        }
        String name = ingredient.getAsString();
        if (name.startsWith("#")) {
            TagKey<Item> tag = TagKey.create(Registries.ITEM, Identifier.parse(name.substring(1)));
            for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(tag)) {
                options.add(new ItemStack(holder.value()));
            }
        } else {
            options.add(new ItemStack(item(name)));
        }
    }

    private static Item item(String name) {
        return BuiltInRegistries.ITEM.getValue(Identifier.parse(name));
    }

    private static Optional<Entry> load(String id) {
        String path = "/data/" + Constants.MOD_ID + "/recipe/" + id + ".json";
        try (InputStream stream = GuideRecipes.class.getResourceAsStream(path)) {
            if (stream == null) {
                return Optional.empty();
            }
            return Optional.of(parse(JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject()));
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private static Entry parse(JsonObject json) {
        List<JsonElement> cells = new ArrayList<>();
        int width = 3;
        if (json.has("pattern")) {
            JsonArray pattern = json.getAsJsonArray("pattern");
            JsonObject key = json.getAsJsonObject("key");
            width = pattern.get(0).getAsString().length();
            for (JsonElement row : pattern) {
                for (char symbol : row.getAsString().toCharArray()) {
                    cells.add(key.get(String.valueOf(symbol)));
                }
            }
        } else {
            json.getAsJsonArray("ingredients").forEach(cells::add);
        }
        JsonObject result = json.getAsJsonObject("result");
        JsonObject components = result.has("components") ? result.getAsJsonObject("components") : null;
        String spell = json.has("spell") ? json.get("spell").getAsString()
                : components != null && components.has("grimoria:tome_spell") ? components.get("grimoria:tome_spell").getAsString() : null;
        return new Entry(width, cells, result.get("id").getAsString(), result.has("count") ? result.get("count").getAsInt() : 1, spell);
    }
}
