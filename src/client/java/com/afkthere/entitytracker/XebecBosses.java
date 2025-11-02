package com.afkthere.entitytracker;

import com.afkthere.entitytracker.boss.*;
import com.afkthere.timers.TimerService;
import com.afkthere.ui.Popups;

import net.minecraft.core.BlockPos;

import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;

public final class XebecBosses {
    public static void init() {
        var luffy = BossSignature.builder("Luffy")
            .hotspot(new BlockPos(105, 205, 10950))
            .label("[BOSS-CLUSTER]")
            .exactCounts(
                2,   // aec
                1,   // inter
                16,  // itemDisp
                0,   // textDisp
                19,  // total
                0    // span
            )
            .build();

        BossRegistry.get().registerSignature(luffy);

        // Example callback: start a 15-minute respawn timer + toast + sound, or trigger your entity tracker
        BossRegistry.get().addListener(event -> {
            if (event.signature.id.equals("Luffy")) {
                Popups.title("Luffy Spawned!", "Respawns in 15:00", 10, 60, 10);
                
                var mc = Minecraft.getInstance();
                SoundEvent sound = SoundEvents.NOTE_BLOCK_PLING.value();
                mc.player.playSound(sound, 1.0f, 1.0f);

                TimerService.get().start("Luffy", 900, 8, 8, 1.5f);
            }
        });
    }
}
