package com.afkthere;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;

import com.afkthere.rules.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class xebecAddons implements ModInitializer {
  public static final String MOD_ID = "xebecaddons";

  @Override
  public void onInitialize() {
    // Register all your toggleable rules here:
    RuleManager.register(new CaneNoStackRule());

    UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
      BlockPos placePos = hit.getBlockPos().relative(hit.getDirection());
      BlockState below = level.getBlockState(placePos.below());
      var ctx = new PlacementRuleContext(
          player, level, hand, (BlockHitResult) hit, placePos, below, player.getItemInHand(hand));
      return RuleManager.evaluate(ctx);
    });
  }
}
