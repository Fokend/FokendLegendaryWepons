package fokend.legendaryweapons;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.configuration.Configuration;
import org.bukkit.plugin.java.JavaPlugin;

// Тут живут цифры. Не нравится баланс? Иди в config.yml и плачь там.
final class Balance {
    private final JavaPlugin plugin;
    private final Set<String> reportedBadValues = ConcurrentHashMap.newKeySet();

    Balance(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    void reload() {
        this.reportedBadValues.clear();
        this.plugin.saveDefaultConfig();
        this.plugin.reloadConfig();
    }

    long cooldownMs(String key) {
        return Math.round(this.number("cooldowns." + key) * 1000.0D);
    }

    double coreUpgradeChance(String coreId) {
        String path = "core_upgrade_chance." + coreId;
        return this.cfg().contains(path) ? this.cfg().getDouble(path) : 0.0D;
    }

    double getDouble(String path) {
        return this.number(path);
    }

    int getInt(String path) {
        return (int) Math.round(this.number(path));
    }

    long seconds(String path) {
        return Math.round(this.number(path) * 1000.0D);
    }

    long ticks(String path) {
        return Math.round(this.number(path) * 20.0D);
    }

    private double number(String path) {
        Configuration cfg = this.cfg();
        Object value = cfg.get(path);
        if (value instanceof Number n) {
            return n.doubleValue();
        }
        Configuration defaults = cfg.getDefaults();
        Object fallback = defaults != null ? defaults.get(path) : null;
        if (fallback instanceof Number n) {
            if (this.reportedBadValues.add(path)) {
                this.plugin.getLogger().warning("config.yml: '" + path + "' is not a number (" + value
                        + "), using the default " + n);
            }
            return n.doubleValue();
        }
        throw new IllegalStateException("config.yml has no number at '" + path + "'");
    }

    private Configuration cfg() {
        return this.plugin.getConfig();
    }
}
