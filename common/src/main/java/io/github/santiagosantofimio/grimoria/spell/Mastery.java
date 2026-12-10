package io.github.santiagosantofimio.grimoria.spell;

public final class Mastery {

    public static final int MAX_LEVEL = 3;
    private static final int LEVEL_TWO_USES = 25;
    private static final int LEVEL_THREE_USES = 100;

    private Mastery() {
    }

    public static int levelFor(int uses) {
        if (uses >= LEVEL_THREE_USES) {
            return 3;
        }
        if (uses >= LEVEL_TWO_USES) {
            return 2;
        }
        return 1;
    }

    public static int usesFor(int level) {
        return level >= 3 ? LEVEL_THREE_USES : level == 2 ? LEVEL_TWO_USES : 0;
    }

    public static double powerMultiplier(int level) {
        return 1.0 + 0.25 * (Math.max(1, Math.min(MAX_LEVEL, level)) - 1);
    }

    public static double costMultiplier(int level) {
        return 1.0 - 0.1 * (Math.max(1, Math.min(MAX_LEVEL, level)) - 1);
    }
}
