package io.github.santiagosantofimio.grimoria.spell;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.HashSet;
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

    private final Map<UUID, Book> books = new HashMap<>();

    private static final class Book {
        private final Set<String> learned = new HashSet<>();
        private final Map<String, Integer> uses = new HashMap<>();
        private boolean guideGiven;
    }

    public static SpellbookStorage get(ServerLevel level) {
        ServerLevel overworld = level.getServer().overworld();
        return overworld.getDataStorage().computeIfAbsent(new SavedData.Factory<>(SpellbookStorage::new, SpellbookStorage::load, null), NAME);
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

    private static SpellbookStorage load(CompoundTag tag, HolderLookup.Provider registries) {
        SpellbookStorage storage = new SpellbookStorage();
        ListTag players = tag.getList(PLAYERS, Tag.TAG_COMPOUND);
        for (int i = 0; i < players.size(); i++) {
            CompoundTag entry = players.getCompound(i);
            Book book = storage.book(NbtUtils.loadUUID(entry.get(ID)));
            ListTag learned = entry.getList(LEARNED, Tag.TAG_STRING);
            for (int j = 0; j < learned.size(); j++) {
                book.learned.add(learned.getString(j));
            }
            book.guideGiven = entry.getBoolean(GUIDE);
            CompoundTag uses = entry.getCompound(USES);
            for (String key : uses.getAllKeys()) {
                book.uses.put(key, uses.getInt(key));
            }
        }
        return storage;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag players = new ListTag();
        books.forEach((id, book) -> {
            CompoundTag entry = new CompoundTag();
            entry.put(ID, NbtUtils.createUUID(id));
            ListTag learned = new ListTag();
            book.learned.forEach(spell -> learned.add(StringTag.valueOf(spell)));
            entry.put(LEARNED, learned);
            CompoundTag uses = new CompoundTag();
            book.uses.forEach(uses::putInt);
            entry.put(USES, uses);
            entry.putBoolean(GUIDE, book.guideGiven);
            players.add(entry);
        });
        tag.put(PLAYERS, players);
        return tag;
    }
}
