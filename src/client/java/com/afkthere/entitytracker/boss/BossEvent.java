package com.afkthere.entitytracker.boss;

import com.afkthere.entitytracker.cluster.ClusterSummary;
import java.util.Set;

public final class BossEvent {
    public final BossSignature signature;
    public final ClusterSummary summary;
    public final long gameTime;
    public final Set<Integer> memberIds;
    public final boolean despawned;

    public BossEvent(BossSignature signature, ClusterSummary summary, long gameTime,
                     Set<Integer> memberIds, boolean despawned) {
        this.signature = signature;
        this.summary = summary;
        this.gameTime = gameTime;
        this.memberIds = memberIds;
        this.despawned = despawned;
    }

    public static BossEvent despawnFrom(BossEvent src, long gameTime) {
        return new BossEvent(src.signature, src.summary, gameTime, src.memberIds, true);
    }
}
