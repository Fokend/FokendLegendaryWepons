package fokend.legendaryweapons;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

// кулдауны. да бесит, меня тоже
final class CooldownManager {
    static final int BAR_LENGTH = 10;
    private static final long STALE_AFTER_MS = 600_000L;
    private static final long PRIORITY_MESSAGE_MS = 2_000L;

    private final Plugin plugin;
    private final Balance balance;
    private final Map<String, Long> startedAt = new ConcurrentHashMap<>();
    private final Map<String, HudEntry> hud = new ConcurrentHashMap<>();
    private final Map<UUID, String> selected = new ConcurrentHashMap<>();
    private final Map<UUID, Long> priorityUntil = new ConcurrentHashMap<>();

    private BukkitTask cleanupTask;
    private BukkitTask hudTask;

    CooldownManager(Plugin plugin, Balance balance) {
        this.plugin = plugin;
        this.balance = balance;
    }

    void startTasks() {
        this.cleanupTask = this.plugin.getServer().getScheduler()
                .runTaskTimer(this.plugin, this::purgeStale, 6000L, 6000L);
        this.hudTask = this.plugin.getServer().getScheduler()
                .runTaskTimer(this.plugin, this::tickHud, 0L, 3L);
    }

    void shutdown() {
        if (this.cleanupTask != null) this.cleanupTask.cancel();
        if (this.hudTask != null) this.hudTask.cancel();
        this.hud.clear();
        this.selected.clear();
        this.priorityUntil.clear();
    }

    boolean isOnCooldown(Player p, String key) {
        return this.remaining(p, key) > 0L;
    }

    long remaining(Player p, String key) {
        Long started = this.startedAt.get(fullKey(p.getUniqueId(), key));
        return started == null ? 0L : Math.max(0L, started + this.balance.cooldownMs(key) - System.currentTimeMillis());
    }

    long remainingSeconds(Player p, String key) {
        return this.remaining(p, key) / 1000L + 1L;
    }

    void start(Player p, String key, String displayName) {
        String fullKey = fullKey(p.getUniqueId(), key);
        this.startedAt.put(fullKey, System.currentTimeMillis());
        this.hud.put(fullKey, new HudEntry(this.balance.cooldownMs(key), displayName));
        this.selected.put(p.getUniqueId(), key);
    }

    void startSilent(Player p, String key) {
        this.startedAt.put(fullKey(p.getUniqueId(), key), System.currentTimeMillis());
    }

    // время старта НЕ удалять!!! один умный перезаходил и сбрасывал себе все кд, спасибо ему большое
    void clear(UUID playerId) {
        String prefix = playerId + ":";
        this.hud.keySet().removeIf(k -> k.startsWith(prefix));
        this.selected.remove(playerId);
        this.priorityUntil.remove(playerId);
    }

    void sendPriorityActionBar(Player p, Component msg) {
        this.priorityUntil.put(p.getUniqueId(), System.currentTimeMillis() + PRIORITY_MESSAGE_MS);
        p.sendActionBar(msg);
    }

    private void purgeStale() {
        long now = System.currentTimeMillis();
        this.startedAt.entrySet().removeIf(e -> {
            String ability = e.getKey().substring(e.getKey().indexOf(':') + 1);
            return now - e.getValue() > Math.max(STALE_AFTER_MS, this.balance.cooldownMs(ability));
        });
    }

    private void tickHud() {
        long now = System.currentTimeMillis();
        this.hud.entrySet().removeIf(entry -> {
            Long started = this.startedAt.get(entry.getKey());
            if (started == null) return true;
            if (now - started < entry.getValue().durationMs()) return false;
            this.playReadySound(entry.getKey());
            return true;
        });

        for (Player p : this.plugin.getServer().getOnlinePlayers()) {
            UUID id = p.getUniqueId();
            if (this.priorityUntil.getOrDefault(id, 0L) > now) continue;

            String prefix = id + ":";
            String current = this.selected.get(id);
            if (current != null && this.isHudActive(prefix + current, now)) {
                this.sendHud(p, current, now);
                continue;
            }
            this.selected.remove(id);
            String next = this.hud.keySet().stream()
                    .filter(k -> k.startsWith(prefix) && this.isHudActive(k, now))
                    .max((a, b) -> {
                        int cmp = Long.compare(this.startedAt.getOrDefault(a, 0L), this.startedAt.getOrDefault(b, 0L));
                        return cmp != 0 ? cmp : a.compareTo(b);
                    })
                    .map(k -> k.substring(prefix.length()))
                    .orElse(null);
            if (next != null) {
                this.selected.put(id, next);
                this.sendHud(p, next, now);
            }
        }
    }

    private void playReadySound(String fullKey) {
        int sep = fullKey.indexOf(':');
        if (sep <= 0) return;
        UUID id;
        try {
            id = UUID.fromString(fullKey.substring(0, sep));
        } catch (IllegalArgumentException e) {
            this.plugin.getLogger().warning("Malformed cooldown key: " + fullKey);
            return;
        }
        Player p = this.plugin.getServer().getPlayer(id);
        if (p != null && p.isOnline()) {
            p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_CHIME, 0.25F, 1.65F);
        }
    }

    private boolean isHudActive(String fullKey, long now) {
        HudEntry entry = this.hud.get(fullKey);
        Long started = this.startedAt.get(fullKey);
        return entry != null && started != null && now - started < entry.durationMs();
    }

    private void sendHud(Player p, String key, long now) {
        String fullKey = fullKey(p.getUniqueId(), key);
        HudEntry entry = this.hud.get(fullKey);
        Long started = this.startedAt.get(fullKey);
        if (entry == null || started == null || entry.durationMs() <= 0L) return;
        long rem = Math.max(0L, entry.durationMs() - (now - started));
        if (rem == 0L) return;

        double ratio = Math.max(0.0D, Math.min(1.0D, (double) rem / (double) entry.durationMs()));
        int filled = (int) Math.round(ratio * BAR_LENGTH);
        Component msg = Component.text(
                        "⚔ " + entry.name() + "  " + String.format(Locale.US, "%.1fs ", rem / 1000.0D),
                        NamedTextColor.GRAY)
                .append(Component.text("▰".repeat(filled), NamedTextColor.AQUA))
                .append(Component.text("▱".repeat(BAR_LENGTH - filled), NamedTextColor.DARK_GRAY));
        p.sendActionBar(msg);
    }

    private static String fullKey(UUID playerId, String key) {
        return playerId + ":" + key;
    }

    private record HudEntry(long durationMs, String name) {
    }
}
