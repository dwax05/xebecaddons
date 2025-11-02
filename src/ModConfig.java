package com.afkthere;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import me.shedaniel.clothconfig2.api.ClothConfigScreenFactory;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ModConfig {
  public static boolean preventStackingCane = true;

  public static Screen createConfigScreen(Screen parent) {
    ConfigBuilder builder = ConfigBuilder.create()
        .setParentScreen(parent)
        .setTitle(Component.literal("Cane Obstructor Settings"));

    ConfigEntryBuilder entryBuilder = builder.entryBuilder();

    builder.getOrCreateCategory(Component.literal("General"))
        .add(entryBuilder.startBooleanToggle(
            Component.literal("Prevent stacking sugar cane"),
            ModConfig.preventStackingCane)
            .setDefaultValue(true)
            .setSaveConsumer(newValue -> ModConfig.preventStackingCane = newValue)
            .build());

    return builder.build();
  }
}
