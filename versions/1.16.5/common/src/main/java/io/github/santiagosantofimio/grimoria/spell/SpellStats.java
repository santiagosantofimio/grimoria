package io.github.santiagosantofimio.grimoria.spell;

public final class SpellStats {

    private final double manaCost;
    private final int cooldownTicks;
    private final double power;
    private final double range;

    public SpellStats(double manaCost, int cooldownTicks, double power, double range) {
        this.manaCost = manaCost;
        this.cooldownTicks = cooldownTicks;
        this.power = power;
        this.range = range;
    }

    public double manaCost() {
        return manaCost;
    }

    public int cooldownTicks() {
        return cooldownTicks;
    }

    public double power() {
        return power;
    }

    public double range() {
        return range;
    }
}
