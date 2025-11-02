package com.afkthere.entitytracker.boss;

public interface BossListener {
    void onBossDetected(BossEvent event);
    void onBossDespawned(BossEvent event);
}
