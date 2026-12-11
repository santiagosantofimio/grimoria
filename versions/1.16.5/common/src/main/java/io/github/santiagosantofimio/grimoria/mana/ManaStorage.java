package io.github.santiagosantofimio.grimoria.mana;

import io.github.santiagosantofimio.grimoria.config.GrimoriaConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ManaStorage extends SavedData {

    private static final String NAME = "grimoria_mana";
    private static final String PLAYERS = "players";
    private static final String ID = "id";
    private static final String MANA = "mana";
    private static final String TICK = "tick";

    public ManaStorage() {
        super(NAME);
    }

    private final Map<UUID, ManaPool> pools = new HashMap<>();

    public static ManaStorage get(ServerLevel level) {
        ServerLevel overworld = level.getServer().overworld();
        return overworld.getDataStorage().computeIfAbsent(ManaStorage::new, NAME);
    }

    public ManaPool poolOf(ServerPlayer player) {
        long now = player.getLevel().getGameTime();
        GrimoriaConfig config = GrimoriaConfig.get();
        ManaPool pool = pools.computeIfAbsent(player.getUUID(), id -> new ManaPool(config.manaMax(), config.manaRegenPerTick(), config.manaMax(), now));
        pool.configure(config.manaMax() + MageGear.maxBonus(player, config.upgradedRobeMana()), config.manaRegenPerTick() + MageGear.regenBonus(player, config.upgradedRobeRegen()));
        pool.update(now);
        setDirty();
        return pool;
    }

    @Override
    public void load(CompoundTag tag) {
        ListTag list = tag.getList(PLAYERS, 10);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            UUID id = NbtUtils.loadUUID(entry.get(ID));
            pools.put(id, new ManaPool(Double.MAX_VALUE, ManaPool.DEFAULT_REGEN_PER_TICK, entry.getDouble(MANA), entry.getLong(TICK)));
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        pools.forEach((id, pool) -> {
            CompoundTag entry = new CompoundTag();
            entry.put(ID, NbtUtils.createUUID(id));
            entry.putDouble(MANA, pool.mana());
            entry.putLong(TICK, pool.lastTick());
            list.add(entry);
        });
        tag.put(PLAYERS, list);
        return tag;
    }
}
