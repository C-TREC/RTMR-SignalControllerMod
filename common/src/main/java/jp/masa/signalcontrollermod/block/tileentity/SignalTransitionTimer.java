package jp.masa.signalcontrollermod.block.tileentity;

/** from the 1.7.10 "server edition" jar (interval 1 tick: due on every rising tick) */
public final class SignalTransitionTimer {
    private int ticks;

    public boolean tick(boolean rising) {
        if (!rising) {
            this.ticks = 0;
            return false;
        } else if (++this.ticks < SignalTransition.RISE_INTERVAL_TICKS) {
            return false;
        } else {
            this.ticks = 0;
            return true;
        }
    }
}
