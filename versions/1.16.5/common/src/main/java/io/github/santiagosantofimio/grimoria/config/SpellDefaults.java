package io.github.santiagosantofimio.grimoria.config;

import io.github.santiagosantofimio.grimoria.spell.SpellStats;

import java.util.Arrays;
import java.util.List;

public final class SpellDefaults {

    public static final class Entry {

        private final String id;
        private final SpellStats stats;

        public Entry(String id, SpellStats stats) {
            this.id = id;
            this.stats = stats;
        }

        public String id() {
            return id;
        }

        public SpellStats stats() {
            return stats;
        }
    }

    public static final Entry FIRE_DART = new Entry("fire_dart", new SpellStats(12.0, 20, 6.0, 24.0));
    public static final Entry FROST_NOVA = new Entry("frost_nova", new SpellStats(25.0, 100, 1.0, 5.0));
    public static final Entry ARCANE_LEAP = new Entry("arcane_leap", new SpellStats(18.0, 40, 1.0, 8.0));
    public static final Entry REMEDY = new Entry("remedy", new SpellStats(20.0, 60, 8.0, 0.0));
    public static final Entry GUST = new Entry("gust", new SpellStats(15.0, 30, 1.0, 8.0));
    public static final Entry AEGIS = new Entry("aegis", new SpellStats(30.0, 200, 1.0, 0.0));

    public static final List<Entry> ALL = Arrays.asList(FIRE_DART, FROST_NOVA, ARCANE_LEAP, REMEDY, GUST, AEGIS);

    private SpellDefaults() {
    }
}
