package com.afkthere.commands;

import com.afkthere.timers.TimerService;
import com.mojang.brigadier.arguments.StringArgumentType;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

import net.minecraft.network.chat.Component;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;

public final class BossTimerCommands {
    private BossTimerCommands() {}

    public static void init() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(
                literal("bosstime")
                    // `/bosstime` → list all active timers and their remaining time
                    .executes(ctx -> {
                        var src = ctx.getSource();
                        var timers = TimerService.get().snapshotTimers();
                        if (timers.isEmpty()) {
                            src.sendFeedback(Component.literal("[Boss] no active timers."));
                            return 1;
                        }
                        timers.values().forEach(t -> {
                            long secs = TimerService.get().remainingSeconds(t.name);
                            if (secs >= 0) {
                                src.sendFeedback(Component.literal("[" + t.name + "] in " + mmss(secs)));
                            }
                        });
                        return 1;
                    })
                    // `/bosstime <name>` → show just one
                    .then(argument("name", StringArgumentType.greedyString())
                        .executes(ctx -> {
                            FabricClientCommandSource src = ctx.getSource();
                            String name = StringArgumentType.getString(ctx, "name");
                            long secs = TimerService.get().remainingSeconds(name);
                            if (secs < 0) {
                                src.sendFeedback(Component.literal("[Boss] no timer for \"" + name + "\"."));
                                return 1;
                            }
                            src.sendFeedback(Component.literal("[" + name + "] in " + mmss(secs)));
                            return 1;
                        })
                    )
            );
        });
    }

    private static String mmss(long s) {
        long m = s / 60;
        long r = s % 60;
        return String.format("%02d:%02d", m, r);
    }
}
