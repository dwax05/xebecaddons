package com.afkthere.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class Popups {
    private Popups() {}

    /** Big center-of-screen title + optional subtitle (fades in/out). */
    public static void title(String title, String subtitle, int fadeInTicks, int stayTicks, int fadeOutTicks) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.gui == null) return;

        // Use whichever exists in your mappings; try setTitleTimes() if setTimes() errors
        mc.gui.setTimes(fadeInTicks, stayTicks, fadeOutTicks);
        mc.gui.setTitle(Component.literal(title));
        if (subtitle != null && !subtitle.isEmpty()) {
            mc.gui.setSubtitle(Component.literal(subtitle));
        }
    }

    /** Action bar message (above the hotbar). */
    public static void actionBar(String msg) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.gui == null) return;
        mc.gui.setOverlayMessage(Component.literal(msg), false);
    }
}
