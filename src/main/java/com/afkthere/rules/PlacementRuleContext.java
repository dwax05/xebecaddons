package com.afkthere.rules;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public record PlacementRuleContext(
        Player player,
        Level level,
        InteractionHand hand,
        BlockHitResult hit,
        BlockPos placePos,       // where vanilla will attempt to place
        BlockState belowState,   // state directly under placePos
        ItemStack held
) { }

