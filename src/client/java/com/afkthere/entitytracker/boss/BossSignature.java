// com.afkthere.entitytracker.boss.BossSignature.java
package com.afkthere.entitytracker.boss;

import com.afkthere.entitytracker.cluster.ClusterSummary;
import net.minecraft.core.BlockPos;

public final class BossSignature {
    public enum Mode { EXACT, TOLERANCE }

    public final String id;      // "Luffy", "Broodmother", etc.
    public final BlockPos hotspot; // where we expect it (exact hotspot)
    public final String requiredLabel; // e.g., "[BOSS-CLUSTER]" (nullable to ignore)

    public final Mode mode;

    // EXPECTED values
    public final int aec, inter, itemDisp, textDisp, total;
    public final long span;

    // TOLERANCES (only used if mode == TOLERANCE)
    public final int aecTol, interTol, itemTol, textTol, totalTol;
    public final long spanTol;

    private BossSignature(Builder b) {
        this.id = b.id;
        this.hotspot = b.hotspot;
        this.requiredLabel = b.requiredLabel;
        this.mode = b.mode;
        this.aec = b.aec; this.inter = b.inter; this.itemDisp = b.itemDisp; this.textDisp = b.textDisp; this.total = b.total;
        this.span = b.span;
        this.aecTol = b.aecTol; this.interTol = b.interTol; this.itemTol = b.itemTol; this.textTol = b.textTol; this.totalTol = b.totalTol;
        this.spanTol = b.spanTol;
    }

    public boolean matches(ClusterSummary s) {
        if (hotspot != null && !hotspot.equals(s.hotspot)) return false;
        if (requiredLabel != null && !requiredLabel.equals(s.label)) return false;

        if (mode == Mode.EXACT) {
            return s.countAEC == aec &&
                   s.countInteractions == inter &&
                   s.countItemDisplays == itemDisp &&
                   s.countTextDisplays == textDisp &&
                   s.totalSpawns == total &&
                   s.tickSpan == span;
        } else {
            return within(s.countAEC, aec, aecTol) &&
                   within(s.countInteractions, inter, interTol) &&
                   within(s.countItemDisplays, itemDisp, itemTol) &&
                   within(s.countTextDisplays, textDisp, textTol) &&
                   within(s.totalSpawns, total, totalTol) &&
                   withinLong(s.tickSpan, span, spanTol);
        }
    }

    private static boolean within(int v, int target, int tol) { return Math.abs(v - target) <= tol; }
    private static boolean withinLong(long v, long target, long tol) { return Math.abs(v - target) <= tol; }

    public static Builder builder(String id) { return new Builder(id); }

    public static final class Builder {
        private final String id;
        private BlockPos hotspot;
        private String requiredLabel;
        private Mode mode = Mode.EXACT;

        private int aec, inter, itemDisp, textDisp, total; private long span;
        private int aecTol, interTol, itemTol, textTol, totalTol; private long spanTol;

        public Builder(String id) { this.id = id; }

        public Builder hotspot(BlockPos p) { this.hotspot = p; return this; }
        public Builder label(String label) { this.requiredLabel = label; return this; }

        public Builder exactCounts(int aec, int inter, int itemDisp, int textDisp, int total, long span) {
            this.mode = Mode.EXACT;
            this.aec = aec; this.inter = inter; this.itemDisp = itemDisp; this.textDisp = textDisp; this.total = total; this.span = span;
            return this;
        }

        public Builder toleranceCounts(int aec, int inter, int itemDisp, int textDisp, int total, long span,
                                       int aecTol, int interTol, int itemTol, int textTol, int totalTol, long spanTol) {
            this.mode = Mode.TOLERANCE;
            this.aec = aec; this.inter = inter; this.itemDisp = itemDisp; this.textDisp = textDisp; this.total = total; this.span = span;
            this.aecTol = aecTol; this.interTol = interTol; this.itemTol = itemTol; this.textTol = textTol; this.totalTol = totalTol; this.spanTol = spanTol;
            return this;
        }

        public BossSignature build() { return new BossSignature(this); }
    }
}
