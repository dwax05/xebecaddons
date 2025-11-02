package com.afkthere.entitytracker.boss;

import com.afkthere.entitytracker.cluster.ClusterSummary;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

public final class BossRegistry {
  private static final BossRegistry INSTANCE = new BossRegistry();

  public static BossRegistry get() {
    return INSTANCE;
  }

  private final List<BossSignature> signatures = new CopyOnWriteArrayList<>();
  private final List<BossListener> listeners = new CopyOnWriteArrayList<>();

  private BossRegistry() {
  }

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

  /** Call this whenever a cluster closes. */
  public void checkAndNotify(ClusterSummary summary, long gameTime) {
    for (var sig : signatures) {
      if (sig.matches(summary)) {
        var evt = new BossEvent(sig, summary, gameTime);
        for (var l : listeners) {
          try {
            l.onBossDetected(evt);
          } catch (Throwable t) {
            t.printStackTrace();
          }
        }
      }
    }
  }
}
