package com.afkthere.rules;

import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

public class CaneNoStackRule implements PlacementRule {
  @Override
  public String id() {
    return "cane_no_stack";
  }

  @Override
  public String displayName() {
    return "Prevent stacking sugar cane";
  }

  @Override
  public boolean defaultEnabled() {
    return true;
  }

  @Override
  public boolean applies(PlacementRuleContext ctx) {
    // Only relevant when holding cane and clicking the top of a cane block
    return ctx.held().is(Items.SUGAR_CANE)
        && ctx.hit().getDirection() == Direction.UP
        && ctx.level().getBlockState(ctx.hit().getBlockPos()).is(Blocks.SUGAR_CANE);
  }

  @Override
  public InteractionResult evaluate(PlacementRuleContext ctx) {
    return InteractionResult.FAIL; // cancel stacking
  }
}
