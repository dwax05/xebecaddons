package com.afkthere.entitytracker.boss;

import com.afkthere.entitytracker.cluster.ClusterSummary;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ConcurrentHashMap;

public final class BossRegistry {
  private static final BossRegistry INSTANCE = new BossRegistry();
  public static BossRegistry get() { return INSTANCE; }

  private final List<BossSignature> signatures = new CopyOnWriteArrayList<>();
  private final List<BossListener> listeners = new CopyOnWriteArrayList<>();
  private final Map<String, BossEvent> active = new ConcurrentHashMap<>();

  private BossRegistry() {}

  // keep your existing add/remove signature & listener methods…
  public void registerSignature(BossSignature sig) {
    signatures.add(sig);
  }

  public void unregisterSignature(BossSignature sig) {
    signatures.remove(sig);
  }

  public void addListener(BossListener l) {
    listeners.add(l);
  }

  public void removeListener(BossListener l) {
    listeners.remove(l);
  }


  /** New overload that also accepts the concrete memberIds. */
  public void checkAndNotify(ClusterSummary summary, long gameTime, Set<Integer> memberIds) {
    for (var sig : signatures) {
      if (sig.matches(summary)) { // same logic you already use
        var evt = new BossEvent(sig, summary, gameTime, new HashSet<>(memberIds), false);
        active.put(sig.id, evt);
        notifyDetected(evt);
      }
    }
  }

  /* Called by watcher when a despawn is detected */
  void notifyDetected(BossEvent evt) {
    for (var l : listeners) {
      try { l.onBossDetected(evt); } catch (Throwable t) { t.printStackTrace(); }
    }
  }

  public void notifyDespawned(BossEvent evt) {
    for (var l : listeners) {
      try { l.onBossDespawned(evt); } catch (Throwable t) { t.printStackTrace(); }
    }
    active.remove(evt.signature.id);
  }

  /** Iterator access for watcher; keeps encapsulation. */
  public Iterator<Map.Entry<String, BossEvent>> activeEntries() {
    return active.entrySet().iterator();
  }
}
