package io.github.santiagosantofimio.grimoria.config;

import io.github.santiagosantofimio.grimoria.spell.SpellStats;

import java.util.Arrays;
import java.util.List;

public final class SpellDefaults {

    public static final class Entry {

        private final String id;
        private final SpellStats stats;
        private final int color;

        public Entry(String id, SpellStats stats, int color) {
            this.id = id;
            this.stats = stats;
            this.color = color;
        }

        public String id() {
            return id;
        }

        public SpellStats stats() {
            return stats;
        }

        public int color() {
            return color;
        }
    }

    public static final Entry FIRE_DART = new Entry("fire_dart", new SpellStats(12.0, 20, 6.0, 24.0), 0xFF8A3D);
    public static final Entry FROST_NOVA = new Entry("frost_nova", new SpellStats(25.0, 100, 1.0, 5.0), 0x7FDBFF);
    public static final Entry ARCANE_LEAP = new Entry("arcane_leap", new SpellStats(18.0, 40, 1.0, 8.0), 0xC77DFF);
    public static final Entry REMEDY = new Entry("remedy", new SpellStats(20.0, 60, 8.0, 0.0), 0x7CE38B);
    public static final Entry GUST = new Entry("gust", new SpellStats(15.0, 30, 1.0, 8.0), 0xD6E6F2);
    public static final Entry AEGIS = new Entry("aegis", new SpellStats(30.0, 200, 1.0, 0.0), 0xFFD257);

    public static final Entry CHAIN_LIGHTNING = new Entry("chain_lightning", new SpellStats(28.0, 60, 6.0, 20.0), 0x9AD1FF);
    public static final Entry LIFE_DRAIN = new Entry("life_drain", new SpellStats(22.0, 50, 5.0, 16.0), 0xE0507A);
    public static final Entry ROOTS = new Entry("roots", new SpellStats(24.0, 160, 1.0, 6.0), 0x8FBF4D);
    public static final Entry FEATHER = new Entry("feather", new SpellStats(16.0, 120, 1.0, 0.0), 0xFFF0C2);
    public static final Entry MAGNET = new Entry("magnet", new SpellStats(8.0, 40, 1.0, 12.0), 0xFF6B6B);
    public static final Entry FAMILIAR = new Entry("familiar", new SpellStats(45.0, 600, 1.0, 0.0), 0x6FF2D8);

    public static final List<Entry> ALL = Arrays.asList(FIRE_DART, FROST_NOVA, ARCANE_LEAP, REMEDY, GUST, AEGIS,
            CHAIN_LIGHTNING, LIFE_DRAIN, ROOTS, FEATHER, MAGNET, FAMILIAR);

    private SpellDefaults() {
    }
}
