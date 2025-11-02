package com.afkthere.rules;

import java.util.*;
import net.minecraft.world.InteractionResult;

public final class RuleManager {
  private static final List<PlacementRule> RULES = new ArrayList<>();
  private static final Map<String, Boolean> ENABLED = new HashMap<>();

  public static void register(PlacementRule rule) {
    RULES.add(rule);
    ENABLED.putIfAbsent(rule.id(), rule.defaultEnabled());
  }

  public static List<PlacementRule> rules() {
    return Collections.unmodifiableList(RULES);
  }

  public static boolean isEnabled(String id) {
    return ENABLED.getOrDefault(id, true);
  }

  public static void setEnabled(String id, boolean v) {
    ENABLED.put(id, v);
  }

  /** Run all enabled rules; the first FAIL cancels placement. */
  public static InteractionResult evaluate(PlacementRuleContext ctx) {
    for (var rule : RULES) {
      if (!isEnabled(rule.id()))
        continue;
      if (!rule.applies(ctx))
        continue;
      var res = rule.evaluate(ctx);
      if (res != InteractionResult.PASS) {
        return res; // returns FAIL (or SUCCESS/CONSUME if a rule ever wants to)
      }
    }
    return InteractionResult.PASS;
  }
}
