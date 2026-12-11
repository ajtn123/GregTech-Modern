package com.gregtechceu.gtceu.api.misc;

/**
 * Times a machine's server ticks while someone is looking at it, for Jade. A watch lasts {@link #WATCH_TICKS} after
 * the last request, so an unwatched machine pays only a game time comparison per tick. Averages are per game tick
 * over the last {@link #WINDOW} ticks, so ticks the machine skips count as zero, as in the GTO edition's tick time
 * display (d9b2f394, 45dc7347).
 */
public final class MachineTickTimer {

    public static final int WATCH_TICKS = 60;
    public static final int WINDOW = 100;

    private final long[] nanos = new long[WINDOW];
    private final long[] stamps = new long[WINDOW];
    private volatile long watchedUntil = Long.MIN_VALUE;
    private long watchedSince;

    /** Keeps timing until {@link #WATCH_TICKS} after {@code gameTime}, starting afresh after a gap. */
    public void watch(long gameTime) {
        if (!isWatched(gameTime)) watchedSince = gameTime;
        watchedUntil = gameTime + WATCH_TICKS;
    }

    public boolean isWatched(long gameTime) {
        return gameTime <= watchedUntil;
    }

    /** Adds {@code elapsed} nanoseconds of work in tick {@code gameTime}. */
    public void record(long gameTime, long elapsed) {
        int i = (int) Math.floorMod(gameTime, (long) WINDOW);
        if (stamps[i] != gameTime) {
            stamps[i] = gameTime;
            nanos[i] = 0;
        }
        nanos[i] += elapsed;
    }

    /** The ticks the average at {@code gameTime} covers: the window, or the time watched if shorter. */
    public int ticksCovered(long gameTime) {
        return (int) Math.max(1, Math.min(WINDOW, gameTime - watchedSince));
    }

    /** Nanoseconds per tick over the ticks before {@code gameTime}. */
    public double averageNanos(long gameTime) {
        int ticks = ticksCovered(gameTime);
        long sum = 0;
        for (int i = 0; i < WINDOW; i++) {
            if (stamps[i] < gameTime && stamps[i] >= gameTime - ticks) sum += nanos[i];
        }
        return (double) sum / ticks;
    }

    /** The slowest tick before {@code gameTime} in the window, in nanoseconds. */
    public long maxNanos(long gameTime) {
        int ticks = ticksCovered(gameTime);
        long max = 0;
        for (int i = 0; i < WINDOW; i++) {
            if (stamps[i] < gameTime && stamps[i] >= gameTime - ticks) max = Math.max(max, nanos[i]);
        }
        return max;
    }
}
