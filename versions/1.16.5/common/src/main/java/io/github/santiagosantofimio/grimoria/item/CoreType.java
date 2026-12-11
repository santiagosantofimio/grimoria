package io.github.santiagosantofimio.grimoria.item;

import java.util.Collections;
import java.util.Arrays;
import java.util.List;

public enum CoreType {
    NONE("none", 1.0, 1.0, 1.0, 1.0),
    EMBER("ember", 1.25, 1.15, 1.0, 1.0),
    CRYSTAL("crystal", 0.9, 0.75, 1.0, 1.0),
    WIND("wind", 1.0, 1.0, 1.4, 1.1),
    TIME("time", 1.0, 1.1, 1.0, 0.7);

    public static final class Stats {

        private final double power;
        private final double cost;
        private final double range;
        private final double cooldown;

        public Stats(double power, double cost, double range, double cooldown) {
            this.power = power;
            this.cost = cost;
            this.range = range;
            this.cooldown = cooldown;
        }

        public double power() {
            return power;
        }

        public double cost() {
            return cost;
        }

        public double range() {
            return range;
        }

        public double cooldown() {
            return cooldown;
        }
    }

    public static final List<CoreType> REAL = Collections.unmodifiableList(Arrays.asList(EMBER, CRYSTAL, WIND, TIME));

    private final String id;
    private final Stats defaults;

    CoreType(String id, double power, double cost, double range, double cooldown) {
        this.id = id;
        this.defaults = new Stats(power, cost, range, cooldown);
    }

    public String id() {
        return id;
    }

    public Stats defaults() {
        return defaults;
    }

    public static CoreType byId(String id) {
        for (CoreType type : REAL) {
            if (type.id.equals(id)) {
                return type;
            }
        }
        return NONE;
    }
}
