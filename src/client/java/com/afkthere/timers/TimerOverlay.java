package com.afkthere.timers;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public final class TimerOverlay {
    private TimerOverlay() {}

    public static void render(GuiGraphics g) {
        var svc = TimerService.get();
        var font = Minecraft.getInstance().font;
        if (font == null) return;

        for (var t : svc.snapshotTimers().values()) {
            long secs = svc.remainingSeconds(t.name);
            if (!t.visible || secs < 0) continue;

            String text = t.name + ": " + formatMMSS(secs);
            g.drawString(font, Component.literal(text), t.x, t.y, 0xFFFFFF, true);

            if (secs == 0L) {
                svc.stop(t.name);
            }
        }
    }

    private static String formatMMSS(long seconds) {
        long mm = seconds / 60;
        long ss = seconds % 60;
        return String.format("%02d:%02d", mm, ss);
    }
}
