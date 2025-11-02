package com.afkthere.entitytracker;

import com.afkthere.entitytracker.cluster.ClusterSummary;
import com.afkthere.timers.TimerBootstrap;
import com.afkthere.commands.BossTimerCommands;
import com.afkthere.entitytracker.boss.BossLifecycleWatcher;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Hotspot logger with simple clustering + "ability"/"boss" classification.
 *
 * - Logs every [SPAWN] (first time seen inside a hotspot) and [DESPAWN] (truly
 * gone).
 * - Per-hotspot rolling cluster window; prints one of:
 * [ABILITY-CLUSTER] (very short, dense burst matching thresholds)
 * [BOSS-CLUSTER] (AEC + Interaction + ItemDisplay present, but not
 * "ability-burst")
 * [CLUSTER-END] (plain end with counts)
 *
 * Uses Mojang mappings; keep in build.gradle:
 * mappings loom.officialMojangMappings()
 */
public final class HotspotVerboseLogger implements ClientModInitializer {

  // ======= CONFIG =======
  // Hotspots as <x,y,z,r>
  private static final int[][] HOTSPOTS = new int[][] {
      { 105, 205, 10950, 2 }
      // add more rows as needed
  };

  // Cluster timing
  private static final int CLUSTER_QUIET_TICKS = 20; // close cluster after this many silent ticks

  private static final int ABILITY_BURST_MAX_TICK_SPAN = 20; // span (last-first) tick count
  private static final int ABILITY_MIN_ITEMDISP = 10;
  private static final int ABILITY_MIN_AEC = 3;
  private static final int ABILITY_MIN_INTER = 1;
  private static final int ABILITY_MAX_TEXTDISP = 1;
  private static final int ABILITY_MIN_TOTAL = 12;

  // Optional log file (also echoes to stdout)
  private static final Path LOG_PATH = Path.of("logs", "xebecaddons-hotspot.log");
  private static final Path CLUSTER_LOG_PATH = Path.of("logs", "xebecaddons-hotspot-clusters.log");

  // ======= STATE =======
  // For each hotspot, track ids seen inside
  private static final Map<BlockPos, Set<Integer>> hotspotSeen = new HashMap<>();

  // One cluster per hotspot
  private static final Map<BlockPos, Cluster> clusters = new HashMap<>();

  // Global dedupe for despawn lines
  private static final Set<Integer> despawnLogged = ConcurrentHashMap.newKeySet();

  @Override
  public void onInitializeClient() {
    ensureLogFile();

    for (int[] hs : HOTSPOTS) {
      hotspotSeen.put(new BlockPos(hs[0], hs[1], hs[2]), ConcurrentHashMap.newKeySet());
    }

    ClientTickEvents.END_CLIENT_TICK.register(client -> {
      if (client == null)
        return;
      Minecraft mc = client;
      if (mc.level == null || mc.player == null)
        return;
      Level level = mc.level;
      if (!isClientWorld(level))
        return;

      long tick = level.getGameTime();

      for (int[] hs : HOTSPOTS) {
        BlockPos key = new BlockPos(hs[0], hs[1], hs[2]);
        Set<Integer> seen = hotspotSeen.get(key);
        if (seen == null)
          continue;

        int r = hs[3];
        AABB box = new AABB(
            hs[0] - r, hs[1] - r, hs[2] - r,
            hs[0] + r + 1, hs[1] + r + 1, hs[2] + r + 1);

        // All entities inside the hotspot bounds this tick
        List<Entity> inside = level.getEntitiesOfClass(Entity.class, box, e -> within(hs, e.position()));
        Set<Integer> current = new HashSet<>(inside.size());

        // Create/lookup cluster for this hotspot
        Cluster cluster = clusters.computeIfAbsent(key, k -> new Cluster(hs));

        for (Entity e : inside) {
          current.add(e.getId());

          // First time we see this entity inside this hotspot => SPAWN
          if (seen.add(e.getId())) {
            onSpawn(e, level);

            // Feed cluster with this spawn event (for counts and timing)
            cluster.ingestSpawn(e, tick);

            // First item in a quiet window -> announce cluster opened
            if (cluster.justOpened) {
              cluster.justOpened = false;
              logf("%s [CLUSTER] near (%d,%d,%d) opened", now(), hs[0], hs[1], hs[2]);
              logClusterf("%s [CLUSTER] near (%d,%d,%d) opened", now(), hs[0], hs[1], hs[2]);
            }
          }
        }

        // Check for despawns (ids we saw previously but not present now)
        List<Integer> toCheck = new ArrayList<>();
        for (int id : seen)
          if (!current.contains(id))
            toCheck.add(id);

        for (int id : toCheck) {
          Entity e = level.getEntity(id);
          if (e == null) {
            if (despawnLogged.add(id)) {
              logf("%s [DESPAWN] id=%d", now(), id);
            }
            seen.remove(id);
            cluster.ingestDespawn(id);
          }
        }

        // Advance cluster window and close if quiet long enough
        cluster.tickQuiet();
        if (cluster.shouldClose()) {
          // Decide classification at close
          String label = classifyCluster(cluster);

          logf("%s %s near (%d,%d,%d) aec=%d inter=%d itemDisp=%d textDisp=%d total=%d span=%d",
              now(), label, hs[0], hs[1], hs[2],
              cluster.countAEC, cluster.countInteractions, cluster.countItemDisplays, cluster.countTextDisplays,
              cluster.totalSpawns(), cluster.tickSpan());

          logClusterf("%s %s near (%d,%d,%d) aec=%d inter=%d itemDisp=%d textDisp=%d total=%d span=%d",
              now(), label, hs[0], hs[1], hs[2],
              cluster.countAEC, cluster.countInteractions, cluster.countItemDisplays, cluster.countTextDisplays,
              cluster.totalSpawns(), cluster.tickSpan());

          // build summary
          ClusterSummary summary = new ClusterSummary(
              new BlockPos(hs[0], hs[1], hs[2]),
              cluster.countAEC,
              cluster.countInteractions,
              cluster.countItemDisplays,
              cluster.countTextDisplays,
              cluster.totalSpawns(),
              cluster.tickSpan(),
              label);

          com.afkthere.entitytracker.boss.BossRegistry.get().checkAndNotify(summary, tick, new HashSet<>(cluster.ids));

          clusters.remove(key);
        }
      }
    });
    XebecBosses.init();
    TimerBootstrap.init();
    BossTimerCommands.init();
    BossLifecycleWatcher.init();
  }

  // ======= LOG LINES =======
  private static void onSpawn(Entity e, Level level) {
    Vec3 p = e.position();
    String pos = String.format("(%.2f,%.2f,%.2f)", p.x, p.y, p.z);
    String type = typeOf(e);
    String cls = e.getClass().getName();
    String dim = dimId(level);
    String bbox = bboxString(e);

    logf("%s [SPAWN] type=%s class=%s id=%d uuid=%s pos=%s dim=%s bbox=%s",
        now(), type, cls, e.getId(), e.getUUID(), pos, dim, bbox);
  }

  // ======= CLUSTER =======
  private static final class Cluster {
    final int[] hs; // <x,y,z,r>

    boolean justOpened = true;
    boolean hadActivity = false;

    // Counts
    int countAEC = 0;
    int countInteractions = 0;
    int countItemDisplays = 0;
    int countTextDisplays = 0;

    // Timing
    Long firstTick = null;
    Long lastTick = null;
    int quietTicks = 0;

    // Optional per-cluster id set (not strictly needed for classification, but
    // useful if extended later)
    final Set<Integer> ids = new HashSet<>();

    Cluster(int[] hs) {
      this.hs = Arrays.copyOf(hs, hs.length);
    }

    void ingestSpawn(Entity e, long tick) {
      ids.add(e.getId());
      hadActivity = true;
      quietTicks = 0;

      // counts
      if (e instanceof AreaEffectCloud)
        countAEC++;
      if (e.getType() == EntityType.INTERACTION)
        countInteractions++;
      if (e instanceof Display.ItemDisplay)
        countItemDisplays++;
      if (e instanceof Display.TextDisplay)
        countTextDisplays++;

      // timing
      if (firstTick == null)
        firstTick = tick;
      lastTick = tick;
    }

    void ingestDespawn(int id) {
      ids.remove(id);
    }

    void tickQuiet() {
      quietTicks++;
    }

    boolean shouldClose() {
      return hadActivity && quietTicks > CLUSTER_QUIET_TICKS;
    }

    int totalSpawns() {
      return countAEC + countInteractions + countItemDisplays + countTextDisplays;
    }

    long tickSpan() {
      if (firstTick == null || lastTick == null)
        return 0L;
      return Math.max(0L, lastTick - firstTick);
    }
  }

  private static String classifyCluster(Cluster c) {
    // Ability burst: short time span AND counts roughly like the sample
    boolean timeShort = c.tickSpan() <= ABILITY_BURST_MAX_TICK_SPAN;
    boolean enoughItems = c.countItemDisplays >= ABILITY_MIN_ITEMDISP;
    boolean enoughAEC = c.countAEC >= ABILITY_MIN_AEC;
    boolean enoughInter = c.countInteractions >= ABILITY_MIN_INTER;
    boolean fewText = c.countTextDisplays <= ABILITY_MAX_TEXTDISP;
    boolean enoughTotal = c.totalSpawns() >= ABILITY_MIN_TOTAL;

    if (timeShort && enoughItems && enoughAEC && enoughInter && fewText && enoughTotal) {
      return "[ABILITY-CLUSTER]";
    }

    // Boss-like ritual: present but not a micro-burst
    boolean bossish = (c.countAEC > 0) && (c.countInteractions > 0) && (c.countItemDisplays > 0);
    if (bossish)
      return "[BOSS-CLUSTER]";

    return "[CLUSTER-END]";
  }

  // ======= UTILS =======
  private static boolean within(int[] hs, Vec3 p) {
    int x = hs[0], y = hs[1], z = hs[2], r = hs[3];
    return Math.abs(p.x - x) <= r && Math.abs(p.y - y) <= r && Math.abs(p.z - z) <= r;
  }

  private static boolean isClientWorld(Level w) {
    return w != null && w.isClientSide;
  }

  private static String dimId(Level w) {
    if (w == null)
      return "<null>";
    ResourceLocation rl = w.dimension().location();
    return rl == null ? "<unknown>" : rl.toString();
  }

  private static String typeOf(Entity e) {
    try {
      ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
      return id == null ? "<unknown>" : id.toString();
    } catch (Throwable t) {
      return "<unknown>";
    }
  }

  private static String bboxString(Entity e) {
    try {
      var a = e.getBoundingBox();
      return String.format("(%.2f,%.2f,%.2f)-(%.2f,%.2f,%.2f)",
          a.minX, a.minY, a.minZ, a.maxX, a.maxY, a.maxZ);
    } catch (Throwable t) {
      return "<bbox-err>";
    }
  }

  private static void ensureLogFile() {
    try {
      Files.createDirectories(LOG_PATH.getParent());
      if (!Files.exists(LOG_PATH))
        Files.createFile(LOG_PATH);
      if (!Files.exists(CLUSTER_LOG_PATH))
        Files.createFile(CLUSTER_LOG_PATH);
    } catch (IOException ignored) {
    }
  }

  private static void logf(String fmt, Object... args) {
    String line = String.format(fmt, args);
    try {
      Files.writeString(LOG_PATH, line + System.lineSeparator(), java.nio.file.StandardOpenOption.APPEND);
    } catch (IOException ignored) {
    }
    System.out.println(line);
  }

  private static void logClusterf(String fmt, Object... args) {
    String line = String.format(fmt, args);
    try {
      Files.writeString(
          CLUSTER_LOG_PATH,
          line + System.lineSeparator(),
          java.nio.file.StandardOpenOption.APPEND);
    } catch (IOException ignored) {
    }
  }

  private static final DateTimeFormatter HHMMSS = DateTimeFormatter.ofPattern("HH:mm:ss");

  private static String now() {
    return LocalTime.now().format(HHMMSS);
  }
}
