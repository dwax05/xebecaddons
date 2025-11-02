package com.afkthere;

import com.afkthere.rules.PlacementRule;
import com.afkthere.rules.RuleManager;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class ModConfigScreen {
  public static Screen create(Screen parent) {
    ConfigBuilder builder = ConfigBuilder.create()
        .setParentScreen(parent)
        .setTitle(Component.literal("Cane Obstructor Settings"));

    ConfigEntryBuilder entry = builder.entryBuilder();
    ConfigCategory cat = builder.getOrCreateCategory(Component.literal("Rules"));

    for (PlacementRule rule : RuleManager.rules()) {
      boolean current = RuleManager.isEnabled(rule.id());
      cat.addEntry(
          entry.startBooleanToggle(Component.literal(rule.displayName()), current)
              .setDefaultValue(rule.defaultEnabled())
              .setSaveConsumer(v -> RuleManager.setEnabled(rule.id(), v))
              .build());
    }

    return builder.build();
  }
}
