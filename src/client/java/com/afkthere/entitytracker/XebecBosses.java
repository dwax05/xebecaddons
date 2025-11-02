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
            2, // aec
            1, // inter
            16, // itemDisp
            0, // textDisp
            19, // total
            0 // span
        )
        .build();

    BossRegistry.get().addListener(new BossListener() {
      @Override
      public void onBossDetected(BossEvent e) {
        if (e.signature.id.equals("Luffy")) {
          Popups.title("Luffy Spawned!", "he's gonna slime u gang", 10, 60, 10);
        }
      }

      @Override
      public void onBossDespawned(BossEvent e) {
        if (e.signature.id.equals("Luffy")) {
          Popups.title("Luffy Defeated!", "Respawn in 15:00", 10, 60, 10);
          TimerService.get().start("Luffy", 900, 8, 8, 1.5f);
        }
      }
    });
  }
}
