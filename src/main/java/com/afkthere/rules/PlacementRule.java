package com.afkthere.rules;

import net.minecraft.world.InteractionResult;

public interface PlacementRule {
  /** Stable string id used for config keys, e.g. "cane_no_stack" */
  String id();

  /** Human-readable name for the config UI. */
  String displayName();

  /** Default on/off. */
  boolean defaultEnabled();

  /** Quick prefilter; return false if this rule is irrelevant. */
  boolean applies(PlacementRuleContext ctx);

  /** Return FAIL to cancel placement, PASS to ignore. */
  InteractionResult evaluate(PlacementRuleContext ctx);
}
