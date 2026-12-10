package io.github.santiagosantofimio.grimoria.item;

public enum WandTier {
    APPRENTICE("apprentice", 1.0, 1.0, 1.0, 2),
    ADEPT("adept", 0.85, 0.85, 1.15, 4),
    MASTER("master", 0.7, 0.7, 1.3, 6),
    ARCHMAGE("archmage", 0.6, 0.6, 1.55, 8);

    private final String id;
    private final double costMultiplier;
    private final double cooldownMultiplier;
    private final double powerMultiplier;
    private final int capacity;

    WandTier(String id, double costMultiplier, double cooldownMultiplier, double powerMultiplier, int capacity) {
        this.id = id;
        this.costMultiplier = costMultiplier;
        this.cooldownMultiplier = cooldownMultiplier;
        this.powerMultiplier = powerMultiplier;
        this.capacity = capacity;
    }

    public String id() {
        return id;
    }

    public double costMultiplier() {
        return costMultiplier;
    }

    public double cooldownMultiplier() {
        return cooldownMultiplier;
    }

    public double powerMultiplier() {
        return powerMultiplier;
    }

    public int capacity() {
        return capacity;
    }
}
