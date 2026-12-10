package io.github.santiagosantofimio.grimoria.mana;

public final class ManaPool {

    public static final double DEFAULT_MAX = 100.0;
    public static final double DEFAULT_REGEN_PER_TICK = 0.1;

    private double max;
    private double regenPerTick;
    private double mana;
    private long lastTick;

    public ManaPool(double max, double regenPerTick, double mana, long lastTick) {
        this.max = max;
        this.regenPerTick = regenPerTick;
        this.mana = Math.max(0.0, Math.min(max, mana));
        this.lastTick = lastTick;
    }

    public static ManaPool full(long now) {
        return new ManaPool(DEFAULT_MAX, DEFAULT_REGEN_PER_TICK, DEFAULT_MAX, now);
    }

    public void configure(double max, double regenPerTick) {
        this.max = max;
        this.regenPerTick = regenPerTick;
        this.mana = Math.min(this.mana, max);
    }

    public void update(long now) {
        if (now > lastTick) {
            mana = Math.min(max, mana + (now - lastTick) * regenPerTick);
        }
        lastTick = now;
    }

    public boolean trySpend(double cost, long now) {
        update(now);
        if (cost < 0.0 || mana < cost) {
            return false;
        }
        mana -= cost;
        return true;
    }

    public void restore(double amount) {
        mana = Math.max(0.0, Math.min(max, mana + amount));
    }

    public double mana() {
        return mana;
    }

    public double regenPerTick() {
        return regenPerTick;
    }

    public double max() {
        return max;
    }

    public long lastTick() {
        return lastTick;
    }
}
