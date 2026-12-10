package io.github.santiagosantofimio.grimoria.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.santiagosantofimio.grimoria.Constants;
import io.github.santiagosantofimio.grimoria.platform.Services;
import io.github.santiagosantofimio.grimoria.spell.SpellStats;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class GrimoriaConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = "grimoria.json";

    private static volatile GrimoriaConfig current = new GrimoriaConfig(defaultsJson());

    private final double manaMax;
    private final double manaRegenPerTick;
    private final boolean spellsDamagePlayers;
    private final boolean giveGuideOnFirstJoin;
    private final double tomeLootChance;
    private final Map<String, SpellStats> spellOverrides = new HashMap<>();

    private GrimoriaConfig(JsonObject json) {
        JsonObject mana = json.getAsJsonObject("mana");
        this.manaMax = positive(mana.get("max"), 100.0);
        this.manaRegenPerTick = nonNegative(mana.get("regenPerTick"), 0.1);
        JsonElement damage = json.get("spellsDamagePlayers");
        this.spellsDamagePlayers = damage != null && damage.isJsonPrimitive() && damage.getAsJsonPrimitive().isBoolean() && damage.getAsBoolean();
        JsonElement guide = json.get("giveGuideOnFirstJoin");
        this.giveGuideOnFirstJoin = guide == null || !guide.isJsonPrimitive() || !guide.getAsJsonPrimitive().isBoolean() || guide.getAsBoolean();
        this.tomeLootChance = Math.min(1.0, nonNegative(json.get("tomeLootChance"), 0.12));
        JsonObject spells = json.getAsJsonObject("spells");
        if (spells != null) {
            for (Map.Entry<String, JsonElement> entry : spells.entrySet()) {
                if (entry.getValue().isJsonObject()) {
                    JsonObject spell = entry.getValue().getAsJsonObject();
                    spellOverrides.put(entry.getKey(), new SpellStats(
                            nonNegative(spell.get("manaCost"), -1.0),
                            (int) nonNegative(spell.get("cooldownTicks"), -1.0),
                            nonNegative(spell.get("power"), -1.0),
                            nonNegative(spell.get("range"), -1.0)));
                }
            }
        }
    }

    public static GrimoriaConfig get() {
        return current;
    }

    public static void load() {
        Path path = Services.PLATFORM.configDir().resolve(FILE_NAME);
        JsonObject defaults = defaultsJson();
        JsonObject merged = copyOf(defaults).getAsJsonObject();
        boolean changed = true;
        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                JsonElement parsed = new JsonParser().parse(reader);
                if (parsed.isJsonObject()) {
                    merged = parsed.getAsJsonObject();
                    changed = fillMissing(merged, defaults);
                }
            } catch (IOException | RuntimeException exception) {
                Constants.LOG.error("No se pudo leer {}, se usan los valores por defecto", path, exception);
                merged = copyOf(defaults).getAsJsonObject();
                changed = false;
            }
        }
        if (changed) {
            try {
                Files.createDirectories(path.getParent());
                try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                    GSON.toJson(merged, writer);
                }
            } catch (IOException exception) {
                Constants.LOG.error("No se pudo escribir {}", path, exception);
            }
        }
        current = new GrimoriaConfig(merged);
    }

    public double manaMax() {
        return manaMax;
    }

    public double manaRegenPerTick() {
        return manaRegenPerTick;
    }

    public double tomeLootChance() {
        return tomeLootChance;
    }

    public boolean giveGuideOnFirstJoin() {
        return giveGuideOnFirstJoin;
    }

    public boolean spellsDamagePlayers() {
        return spellsDamagePlayers;
    }

    public SpellStats spellStats(String id, SpellStats defaults) {
        SpellStats override = spellOverrides.get(id);
        if (override == null) {
            return defaults;
        }
        return new SpellStats(
                override.manaCost() >= 0 ? override.manaCost() : defaults.manaCost(),
                override.cooldownTicks() >= 0 ? override.cooldownTicks() : defaults.cooldownTicks(),
                override.power() >= 0 ? override.power() : defaults.power(),
                override.range() >= 0 ? override.range() : defaults.range());
    }

    private static JsonElement copyOf(JsonElement element) {
        return new JsonParser().parse(element.toString());
    }

    private static boolean fillMissing(JsonObject target, JsonObject defaults) {
        boolean changed = false;
        for (Map.Entry<String, JsonElement> entry : defaults.entrySet()) {
            JsonElement existing = target.get(entry.getKey());
            if (existing == null) {
                target.add(entry.getKey(), copyOf(entry.getValue()));
                changed = true;
            } else if (existing.isJsonObject() && entry.getValue().isJsonObject()) {
                changed |= fillMissing(existing.getAsJsonObject(), entry.getValue().getAsJsonObject());
            }
        }
        return changed;
    }

    private static double positive(JsonElement element, double fallback) {
        double value = number(element, fallback);
        return value > 0.0 ? value : fallback;
    }

    private static double nonNegative(JsonElement element, double fallback) {
        double value = number(element, fallback);
        return value >= 0.0 ? value : fallback;
    }

    private static double number(JsonElement element, double fallback) {
        if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
            return element.getAsDouble();
        }
        return fallback;
    }

    private static JsonObject defaultsJson() {
        JsonObject root = new JsonObject();
        JsonObject mana = new JsonObject();
        mana.addProperty("max", 100.0);
        mana.addProperty("regenPerTick", 0.1);
        root.add("mana", mana);
        root.addProperty("spellsDamagePlayers", false);
        root.addProperty("giveGuideOnFirstJoin", true);
        root.addProperty("tomeLootChance", 0.12);
        JsonObject spells = new JsonObject();
        for (SpellDefaults.Entry entry : SpellDefaults.ALL) {
            JsonObject spell = new JsonObject();
            spell.addProperty("manaCost", entry.stats().manaCost());
            spell.addProperty("cooldownTicks", entry.stats().cooldownTicks());
            spell.addProperty("power", entry.stats().power());
            spell.addProperty("range", entry.stats().range());
            spells.add(entry.id(), spell);
        }
        root.add("spells", spells);
        return root;
    }
}
