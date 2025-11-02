package com.afkthere.entitytracker.boss;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;

import java.util.Iterator;
import java.util.Map;

public final class BossLifecycleWatcher {
  private BossLifecycleWatcher() {}

  public static void init() {
    ClientTickEvents.END_CLIENT_TICK.register(client -> {
      if (client == null || client.level == null) return;

      var level = client.level;
      var registry = BossRegistry.get();

      for (Iterator<Map.Entry<String, BossEvent>> it = registry.activeEntries(); it.hasNext();) {
        var entry = it.next();
        var evt = entry.getValue();

        boolean allGone = evt.memberIds.stream().allMatch(id -> level.getEntity(id) == null);
        if (allGone) {
      var despawnEvt = BossEvent.despawnFrom(evt, level.getGameTime());
          registry.notifyDespawned(despawnEvt);
          it.remove();
        }
      }
    });
  }
}
