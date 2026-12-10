package io.github.santiagosantofimio.grimoria.spell;

import io.github.santiagosantofimio.grimoria.Constants;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class SpellbookStorage extends SavedData {

    private static final String NAME = "grimoria_spellbooks";
    private static final String PLAYERS = "players";
    private static final String ID = "id";
    private static final String LEARNED = "learned";
    private static final String USES = "uses";
    private static final String GUIDE = "guide";

    private static final Codec<SpellbookStorage> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Entry.CODEC.listOf().fieldOf(PLAYERS).forGetter(SpellbookStorage::entries)).apply(instance, SpellbookStorage::fromEntries));

    private static final SavedDataType<SpellbookStorage> TYPE = new SavedDataType<>(Constants.id(NAME), SpellbookStorage::new, CODEC, null);

    private final Map<UUID, Book> books = new HashMap<>();

    private static final class Book {
        private final Set<String> learned = new HashSet<>();
        private final Map<String, Integer> uses = new HashMap<>();
        private boolean guideGiven;
    }

    public static SpellbookStorage get(ServerLevel level) {
        ServerLevel overworld = level.getServer().overworld();
        return overworld.getDataStorage().computeIfAbsent(TYPE);
    }

    private Book book(UUID id) {
        return books.computeIfAbsent(id, key -> new Book());
    }

    public boolean isLearned(ServerPlayer player, String spellId) {
        return book(player.getUUID()).learned.contains(spellId);
    }

    public boolean learn(ServerPlayer player, String spellId) {
        boolean added = book(player.getUUID()).learned.add(spellId);
        if (added) {
            setDirty();
        }
        return added;
    }

    public boolean forget(ServerPlayer player, String spellId) {
        boolean removed = book(player.getUUID()).learned.remove(spellId);
        if (removed) {
            setDirty();
        }
        return removed;
    }

    public boolean claimGuide(ServerPlayer player) {
        Book book = book(player.getUUID());
        if (book.guideGiven) {
            return false;
        }
        book.guideGiven = true;
        setDirty();
        return true;
    }

    public int uses(ServerPlayer player, String spellId) {
        return book(player.getUUID()).uses.getOrDefault(spellId, 0);
    }

    public int addUse(ServerPlayer player, String spellId) {
        Book book = book(player.getUUID());
        int total = book.uses.merge(spellId, 1, Integer::sum);
        setDirty();
        return total;
    }

    public int level(ServerPlayer player, String spellId) {
        return Mastery.levelFor(uses(player, spellId));
    }

    private List<Entry> entries() {
        List<Entry> result = new ArrayList<>();
        books.forEach((id, book) -> result.add(new Entry(id, new ArrayList<>(book.learned), new HashMap<>(book.uses), book.guideGiven)));
        return result;
    }

    private static SpellbookStorage fromEntries(List<Entry> entries) {
        SpellbookStorage storage = new SpellbookStorage();
        for (Entry entry : entries) {
            Book book = storage.book(entry.id());
            book.learned.addAll(entry.learned());
            book.uses.putAll(entry.uses());
            book.guideGiven = entry.guide();
        }
        return storage;
    }

    private record Entry(UUID id, List<String> learned, Map<String, Integer> uses, boolean guide) {

        private static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                UUIDUtil.CODEC.fieldOf(ID).forGetter(Entry::id),
                Codec.STRING.listOf().fieldOf(LEARNED).forGetter(Entry::learned),
                Codec.unboundedMap(Codec.STRING, Codec.INT).fieldOf(USES).forGetter(Entry::uses),
                Codec.BOOL.optionalFieldOf(GUIDE, false).forGetter(Entry::guide)).apply(instance, Entry::new));
    }
}
