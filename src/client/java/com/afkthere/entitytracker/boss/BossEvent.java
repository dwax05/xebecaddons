package com.afkthere.entitytracker.boss;

import com.afkthere.entitytracker.cluster.ClusterSummary;

public final class BossEvent {
    public final BossSignature signature;
    public final ClusterSummary summary;
    public final long gameTime;

    public BossEvent(BossSignature signature, ClusterSummary summary, long gameTime) {
        this.signature = signature;
        this.summary = summary;
        this.gameTime = gameTime;
    }
}
