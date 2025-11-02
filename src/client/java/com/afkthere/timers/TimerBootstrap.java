package com.afkthere.timers;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

public final class TimerBootstrap {
    private TimerBootstrap() {}

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client == null || client.level == null) return;
            TimerService.get().onClientTick(client.level.getGameTime());
        });

        // The callback’s 2nd param is whatever your mappings use (float or DeltaTracker).
        // We don’t reference it, so no import/type needed.
        HudRenderCallback.EVENT.register((guiGraphics, __ignored) -> {
            TimerOverlay.render(guiGraphics);
        });
    }
}
