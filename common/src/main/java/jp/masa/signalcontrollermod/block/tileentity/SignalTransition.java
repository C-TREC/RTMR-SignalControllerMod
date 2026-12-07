package jp.masa.signalcontrollermod.block.tileentity;

/** from the 1.7.10 "server edition" (伺服器專用版) jar: falls apply at once, rises one level per step */
public final class SignalTransition {
    public static final int MIN_LEVEL = 1;
    public static final int MAX_LEVEL = 6;
    public static final int RISE_INTERVAL_TICKS = 1;

    private SignalTransition() {
    }

    public static boolean isRising(int currentLevel, int targetLevel) {
        return normalize(currentLevel) < normalize(targetLevel);
    }

    public static int nextLevel(int currentLevel, int targetLevel, boolean riseStepDue) {
        int current = normalize(currentLevel);
        int target = normalize(targetLevel);
        return target <= current ? target : (riseStepDue ? Math.min(current + 1, target) : current);
    }

    private static int normalize(int level) {
        return Math.max(MIN_LEVEL, Math.min(MAX_LEVEL, level));
    }
}
