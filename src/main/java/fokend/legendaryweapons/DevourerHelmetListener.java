package fokend.legendaryweapons;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityExhaustionEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

/**
 * Passive abilities for the Devourer Helmet (Шлем Пожирателя):
 * <ol>
 *   <li>Hunger: killing a mob restores 1 heart, while hunger exhaustion drains twice as fast.</li>
 *   <li>Devour: taking real non-lethal damage consumes one random eligible item (food, diamond+ weapon,
 *       or diamond+ armor) from the main inventory (slots 0-35, never legendaries or equipped armor)
 *       and grants the corresponding buff.</li>
 * </ol>
 *
 * <p>Stateless by design: armor attributes live on the item itself and cooldowns live in
 * {@link CooldownManager}, so there are no per-player maps or tasks that can leak memory.
 */
final class DevourerHelmetListener implements Listener {
    static final String COOLDOWN_KEY = "devourer_devour";
    private static final int MAIN_INVENTORY_SLOTS = 36;

    private static final Set<Material> ELIGIBLE_WEAPONS = buildEligibleWeapons();
    private static final Set<Material> ELIGIBLE_ARMOR = EnumSet.of(
            Material.DIAMOND_HELMET,
            Material.DIAMOND_CHESTPLATE,
            Material.DIAMOND_LEGGINGS,
            Material.DIAMOND_BOOTS,
            Material.NETHERITE_HELMET,
            Material.NETHERITE_CHESTPLATE,
            Material.NETHERITE_LEGGINGS,
            Material.NETHERITE_BOOTS);

    enum DevourCategory {
        FOOD,
        WEAPON,
        ARMOR
    }

    private final FokendLegendaryWepons plugin;

    DevourerHelmetListener(FokendLegendaryWepons plugin) {
        this.plugin = plugin;
    }

    private static Set<Material> buildEligibleWeapons() {
        EnumSet<Material> set = EnumSet.of(
                Material.DIAMOND_SWORD,
                Material.NETHERITE_SWORD,
                Material.DIAMOND_AXE,
                Material.NETHERITE_AXE,
                Material.TRIDENT,
                Material.MACE);
        for (String extra : List.of("DIAMOND_SPEAR", "NETHERITE_SPEAR")) {
            try {
                set.add(Material.valueOf(extra));
            } catch (IllegalArgumentException ignored) {
                // Only present on versions with spears (1.21.11+).
            }
        }
        return set;
    }

    private boolean isWearingHelmet(Player player) {
        return this.plugin.isLegendary(player.getInventory().getHelmet(), FokendLegendaryWepons.ID_DEVOURER_HELMET);
    }

    /** Classifies an inventory item for Devour, returning {@code null} if it must never be eaten. */
    DevourCategory classify(ItemStack stack) {
        if (stack == null || stack.getAmount() <= 0) {
            return null;
        }
        Material mat = stack.getType();
        if (mat.isAir()) {
            return null;
        }
        // Never destroy any legendary item or crafting core.
        if (this.plugin.getId(stack) != null) {
            return null;
        }
        if (mat.isEdible()) {
            return DevourCategory.FOOD;
        }
        if (ELIGIBLE_WEAPONS.contains(mat)) {
            return DevourCategory.WEAPON;
        }
        if (ELIGIBLE_ARMOR.contains(mat)) {
            return DevourCategory.ARMOR;
        }
        return null;
    }

    /** Passive 1A: killing a mob restores configurable HP (default 2.0 = 1 heart). */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMobDeath(EntityDeathEvent e) {
        LivingEntity dead = e.getEntity();
        if (dead instanceof Player || dead instanceof ArmorStand) {
            return;
        }
        if (dead.hasMetadata(FokendLegendaryWepons.META_RA_DOLL)
                || dead.hasMetadata(FokendLegendaryWepons.META_TWIN)) {
            return;
        }
        Player killer = dead.getKiller();
        if (killer == null || !killer.isOnline() || killer.isDead()) {
            return;
        }
        if (!this.isWearingHelmet(killer)) {
            return;
        }
        if (this.plugin.abilityDisabled(null, FokendLegendaryWepons.ID_DEVOURER_HELMET)) {
            return;
        }

        double heal = this.plugin.balance.getDouble("devourer_helmet.kill_heal");
        if (heal <= 0.0D) {
            return;
        }
        double current = killer.getHealth();
        if (current <= 0.0D) {
            return;
        }
        AttributeInstance maxHpAttr = killer.getAttribute(Attribute.MAX_HEALTH);
        double maxHp = maxHpAttr != null ? maxHpAttr.getValue() : 20.0D;
        if (current < maxHp) {
            killer.setHealth(Math.min(maxHp, current + heal));
        }
    }

    /** Passive 1B: hunger drains twice as fast while the helmet is worn. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onExhaustion(EntityExhaustionEvent e) {
        if (!(e.getEntity() instanceof Player player)) {
            return;
        }
        if (e.getExhaustion() <= 0.0F) {
            return;
        }
        if (!this.isWearingHelmet(player)) {
            return;
        }
        if (this.plugin.abilityDisabled(null, FokendLegendaryWepons.ID_DEVOURER_HELMET)) {
            return;
        }

        double multiplier = this.plugin.balance.getDouble("devourer_helmet.hunger_multiplier");
        if (Double.isFinite(multiplier) && multiplier > 0.0D) {
            e.setExhaustion((float) (e.getExhaustion() * multiplier));
        }
    }

    /** Passive 2: taking real non-lethal damage consumes one eligible item from slots 0-35 for a buff. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerDamage(EntityDamageEvent e) {
        if (!(e.getEntity() instanceof Player player)) {
            return;
        }
        if (!player.isOnline() || player.isDead()) {
            return;
        }
        GameMode mode = player.getGameMode();
        if (mode == GameMode.CREATIVE || mode == GameMode.SPECTATOR) {
            return;
        }
        double finalDamage = e.getFinalDamage();
        if (finalDamage <= 0.0D) {
            return;
        }
        // Do not consume inventory items on a lethal blow (avoids pointless loss & death-drop desync).
        if (player.getHealth() - finalDamage <= 0.0D) {
            return;
        }
        if (!this.isWearingHelmet(player)) {
            return;
        }
        if (this.plugin.abilityDisabled(null, FokendLegendaryWepons.ID_DEVOURER_HELMET)) {
            return;
        }
        if (this.plugin.cooldowns.isOnCooldown(player, "devourer_devour")) {
            return;
        }

        PlayerInventory inv = player.getInventory();
        List<Integer> eligibleSlots = new ArrayList<>();
        for (int slot = 0; slot < MAIN_INVENTORY_SLOTS; slot++) {
            if (this.classify(inv.getItem(slot)) != null) {
                eligibleSlots.add(slot);
            }
        }
        if (eligibleSlots.isEmpty()) {
            return;
        }

        int chosenSlot = eligibleSlots.get(ThreadLocalRandom.current().nextInt(eligibleSlots.size()));
        ItemStack chosen = inv.getItem(chosenSlot);
        DevourCategory category = this.classify(chosen);
        if (chosen == null || category == null) {
            return;
        }

        // Prepare buff and cooldown BEFORE mutating the inventory so a bad config/state can never delete an item without reward.
        long cooldownMs = this.plugin.balance.cooldownMs("devourer_devour");
        DevourReward reward = this.buildReward(category);

        // Consume exactly 1 unit atomically through setItem so there are no ghost stacks or dupes.
        if (chosen.getAmount() > 1) {
            ItemStack remaining = chosen.clone();
            remaining.setAmount(chosen.getAmount() - 1);
            inv.setItem(chosenSlot, remaining);
        } else {
            inv.setItem(chosenSlot, null);
        }

        if (cooldownMs > 0L) {
            this.plugin.cooldowns.start(player, "devourer_devour", "Пожирание");
        }

        player.addPotionEffect(reward.effect());
        this.plugin.cooldowns.sendPriorityActionBar(player, reward.message());
        player.playSound(player.getLocation(), Sound.ENTITY_GENERIC_EAT, 0.9F, 0.85F);
    }

    private DevourReward buildReward(DevourCategory category) {
        return switch (category) {
            case FOOD -> new DevourReward(
                    new PotionEffect(
                            PotionEffectType.SATURATION,
                            clampTicks(this.plugin.balance.ticks("devourer_helmet.food_saturation_seconds")),
                            1,
                            false,
                            true,
                            true),
                    Component.text("Шлем поглотил еду → Сытость II!", NamedTextColor.GOLD));
            case WEAPON -> new DevourReward(
                    new PotionEffect(
                            PotionEffectType.STRENGTH,
                            clampTicks(this.plugin.balance.ticks("devourer_helmet.weapon_strength_seconds")),
                            2,
                            false,
                            true,
                            true),
                    Component.text("Шлем поглотил оружие → Сила III!", NamedTextColor.RED));
            case ARMOR -> new DevourReward(
                    new PotionEffect(
                            PotionEffectType.RESISTANCE,
                            clampTicks(this.plugin.balance.ticks("devourer_helmet.armor_resistance_seconds")),
                            2,
                            false,
                            true,
                            true),
                    Component.text("Шлем поглотил броню → Сопротивление III!", NamedTextColor.AQUA));
        };
    }

    private static int clampTicks(long rawTicks) {
        return (int) Math.clamp(rawTicks, 1L, Integer.MAX_VALUE);
    }

    private record DevourReward(PotionEffect effect, Component message) {
    }
}
