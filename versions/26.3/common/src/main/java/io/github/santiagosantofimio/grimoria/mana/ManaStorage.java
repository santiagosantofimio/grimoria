package io.github.santiagosantofimio.grimoria.mana;

import io.github.santiagosantofimio.grimoria.Constants;
import io.github.santiagosantofimio.grimoria.config.GrimoriaConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class ManaStorage extends SavedData {

    private static final String NAME = "grimoria_mana";
    private static final String PLAYERS = "players";
    private static final String ID = "id";
    private static final String MANA = "mana";
    private static final String TICK = "tick";

    private static final Codec<ManaStorage> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Entry.CODEC.listOf().fieldOf(PLAYERS).forGetter(ManaStorage::entries)).apply(instance, ManaStorage::fromEntries));

    private static final SavedDataType<ManaStorage> TYPE = new SavedDataType<>(Constants.id(NAME), ManaStorage::new, CODEC, null);

    private final Map<UUID, ManaPool> pools = new HashMap<>();

    public static ManaStorage get(ServerLevel level) {
        ServerLevel overworld = level.getServer().overworld();
        return overworld.getDataStorage().computeIfAbsent(TYPE);
    }

    public ManaPool poolOf(ServerPlayer player) {
        long now = player.level().getGameTime();
        GrimoriaConfig config = GrimoriaConfig.get();
        ManaPool pool = pools.computeIfAbsent(player.getUUID(), id -> new ManaPool(config.manaMax(), config.manaRegenPerTick(), config.manaMax(), now));
        pool.configure(config.manaMax() + MageGear.maxBonus(player, config.upgradedRobeMana()), config.manaRegenPerTick() + MageGear.regenBonus(player, config.upgradedRobeRegen()));
        pool.update(now);
        setDirty();
        return pool;
    }

    private List<Entry> entries() {
        List<Entry> result = new ArrayList<>();
        pools.forEach((id, pool) -> result.add(new Entry(id, pool.mana(), pool.lastTick())));
        return result;
    }

    private static ManaStorage fromEntries(List<Entry> entries) {
        ManaStorage storage = new ManaStorage();
        for (Entry entry : entries) {
            storage.pools.put(entry.id(), new ManaPool(Double.MAX_VALUE, ManaPool.DEFAULT_REGEN_PER_TICK, entry.mana(), entry.tick()));
        }
        return storage;
    }

    private record Entry(UUID id, double mana, long tick) {

        private static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                UUIDUtil.CODEC.fieldOf(ID).forGetter(Entry::id),
                Codec.DOUBLE.fieldOf(MANA).forGetter(Entry::mana),
                Codec.LONG.fieldOf(TICK).forGetter(Entry::tick)).apply(instance, Entry::new));
    }
}
