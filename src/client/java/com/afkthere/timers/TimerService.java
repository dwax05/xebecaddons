package com.afkthere.timers;

import net.minecraft.client.Minecraft;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class TimerService {

    private static final TimerService INSTANCE = new TimerService();
    public static TimerService get() { return INSTANCE; }

    public static final class TimerEntry {
        public final String name;
        public long endTick;   // minecraft game tick when it ends
        public int x;          // screen pixels from top-left
        public int y;          // screen pixels from top-left
        public float scale;    // hud scale, e.g., 1.0f default
        public boolean visible;

        TimerEntry(String name, long endTick, int x, int y, float scale) {
            this.name = name;
            this.endTick = endTick;
            this.x = x;
            this.y = y;
            this.scale = scale;
            this.visible = true;
        }
    }

    private final Map<String, TimerEntry> timers = new ConcurrentHashMap<>();
    private volatile long currentTick = 0L;

    private TimerService() {}

    /** Call each client tick. */
    public void onClientTick(long gameTick) {
        this.currentTick = gameTick;
        // Auto-hide expired timers (keep them for 1 more tick so HUD prints 00:00 once)
        timers.values().removeIf(t -> remainingSeconds(t) <= 0 && !t.visible);
    }

    /** Start or restart a timer for `name` lasting `seconds`. Position/scale are per-timer. */
    public void start(String name, long seconds, int x, int y, float scale) {
        long gt = currentGameTick();
        long endTick = gt + Math.max(0, seconds) * 20L;
        timers.compute(name, (k, old) -> {
            if (old == null) return new TimerEntry(name, endTick, x, y, scale);
            old.endTick = endTick;
            old.x = x; old.y = y; old.scale = scale; old.visible = true;
            return old;
        });
    }

    /** Stop (hide) a timer; it will disappear next cleanup. */
    public void stop(String name) {
        TimerEntry t = timers.get(name);
        if (t != null) t.visible = false;
    }

    /** Hard remove. */
    public void remove(String name) { timers.remove(name); }

    /** Set position (pixels) for an existing timer. */
    public void setPosition(String name, int x, int y) {
        TimerEntry t = timers.get(name);
        if (t != null) { t.x = x; t.y = y; }
    }

    /** Set scale for an existing timer. */
    public void setScale(String name, float scale) {
        TimerEntry t = timers.get(name);
        if (t != null) t.scale = scale;
    }

    /** Remaining whole seconds for a timer; -1 if missing. */
    public long remainingSeconds(String name) {
        TimerEntry t = timers.get(name);
        return t == null ? -1 : remainingSeconds(t);
    }

    private long remainingSeconds(TimerEntry t) {
        long gt = currentGameTick();
        long ticksLeft = Math.max(0, t.endTick - gt);
        return ticksLeft / 20L;
    }

    /** Called by renderer. */
    public Map<String, TimerEntry> snapshotTimers() {
        return Map.copyOf(timers);
    }

    private static long currentGameTick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.level != null) {
            return mc.level.getGameTime();
        }
        return 0L;
    }
}
