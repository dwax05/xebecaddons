package com.afkthere.entitytracker.cluster;

import net.minecraft.core.BlockPos;

public final class ClusterSummary {
    public final BlockPos hotspot;   // the (x,y,z) key of the hotspot that closed
    public final int countAEC;
    public final int countInteractions;
    public final int countItemDisplays;
    public final int countTextDisplays;
    public final int totalSpawns;
    public final long tickSpan;      // lastTick - firstTick
    public final String label;       // "[BOSS-CLUSTER]" | "[ABILITY-CLUSTER]" | "[CLUSTER-END]"

    public ClusterSummary(BlockPos hotspot,
                          int countAEC, int countInteractions, int countItemDisplays, int countTextDisplays,
                          int totalSpawns, long tickSpan, String label) {
        this.hotspot = hotspot;
        this.countAEC = countAEC;
        this.countInteractions = countInteractions;
        this.countItemDisplays = countItemDisplays;
        this.countTextDisplays = countTextDisplays;
        this.totalSpawns = totalSpawns;
        this.tickSpan = tickSpan;
        this.label = label;
    }
}
