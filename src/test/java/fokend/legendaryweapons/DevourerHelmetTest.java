package fokend.legendaryweapons;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collection;
import java.util.List;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Zombie;
import org.bukkit.event.block.BlockDispenseEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityExhaustionEvent;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

/** Covers Devourer Helmet item stats, both passives, anti-dupe/protection rules, and kill switch. */
class DevourerHelmetTest extends PluginTestBase {

    private static EntityDamageEvent damageEvent(PlayerMock player, double amount) {
        DamageSource source = DamageSource.builder(DamageType.GENERIC).build();
        return new EntityDamageEvent(player, EntityDamageEvent.DamageCause.CUSTOM, source, amount);
    }

    @Test
    @SuppressWarnings("deprecation")
    void itemHasCorrectCmdMaxStackAndNetheriteArmorAttributes() {
        ItemStack helmet = this.plugin.items.devourerHelmet();
        assertEquals(Material.CARVED_PUMPKIN, helmet.getType());
        assertEquals(FokendLegendaryWepons.ID_DEVOURER_HELMET, this.plugin.getId(helmet));

        ItemMeta meta = helmet.getItemMeta();
        assertNotNull(meta);
        assertEquals(1, meta.getMaxStackSize(), "helmet must not stack to 64");
        assertTrue(meta.hasCustomModelData());
        assertEquals(30005, meta.getCustomModelData());

        Collection<AttributeModifier> armor = meta.getAttributeModifiers(Attribute.ARMOR);
        assertNotNull(armor);
        assertTrue(armor.stream().anyMatch(m -> m.getAmount() == 3.0D && m.getSlotGroup() == EquipmentSlotGroup.HEAD));

        Collection<AttributeModifier> toughness = meta.getAttributeModifiers(Attribute.ARMOR_TOUGHNESS);
        assertNotNull(toughness);
        assertTrue(toughness.stream().anyMatch(m -> m.getAmount() == 3.0D && m.getSlotGroup() == EquipmentSlotGroup.HEAD));

        Collection<AttributeModifier> kb = meta.getAttributeModifiers(Attribute.KNOCKBACK_RESISTANCE);
        assertNotNull(kb);
        assertTrue(kb.stream().anyMatch(m -> Double.compare(m.getAmount(), 0.1D) == 0 && m.getSlotGroup() == EquipmentSlotGroup.HEAD));
    }

    @Test
    void mobKillHealsOneHeartAndRespectsMaxHealthAndFakeEntities() throws Exception {
        World world = this.server.addSimpleWorld("world");
        PlayerMock player = this.server.addPlayer("Devourer");
        player.teleport(new Location(world, 0, 64, 0));
        player.getInventory().setHelmet(this.plugin.items.devourerHelmet());
        player.setHealth(14.0D);

        Zombie zombie = (Zombie) world.spawnEntity(new Location(world, 1, 64, 0), EntityType.ZOMBIE);
        zombie.setKiller(player);
        callListener(EntityDeathEvent.getHandlerList(), DevourerHelmetListener.class,
                new EntityDeathEvent(zombie, DamageSource.builder(DamageType.PLAYER_ATTACK).build(), List.of()));
        assertEquals(16.0D, player.getHealth(), 1e-6, "mob kill should restore 1 heart (2.0 HP)");

        // Killing a player must NOT heal
        PlayerMock victim = this.server.addPlayer("Victim");
        victim.setKiller(player);
        callListener(EntityDeathEvent.getHandlerList(), DevourerHelmetListener.class,
                new EntityDeathEvent(victim, DamageSource.builder(DamageType.PLAYER_ATTACK).build(), List.of()));
        assertEquals(16.0D, player.getHealth(), 1e-6, "player kill must not trigger mob-kill heal");

        // Killing a Ra doll or armor stand must NOT heal
        Zombie doll = (Zombie) world.spawnEntity(new Location(world, 2, 64, 0), EntityType.ZOMBIE);
        doll.setMetadata(FokendLegendaryWepons.META_RA_DOLL, new FixedMetadataValue(this.plugin, player.getUniqueId().toString()));
        doll.setKiller(player);
        callListener(EntityDeathEvent.getHandlerList(), DevourerHelmetListener.class,
                new EntityDeathEvent(doll, DamageSource.builder(DamageType.PLAYER_ATTACK).build(), List.of()));
        assertEquals(16.0D, player.getHealth(), 1e-6, "Ra doll must not trigger mob-kill heal");

        ArmorStand stand = (ArmorStand) world.spawnEntity(new Location(world, 3, 64, 0), EntityType.ARMOR_STAND);
        stand.setKiller(player);
        callListener(EntityDeathEvent.getHandlerList(), DevourerHelmetListener.class,
                new EntityDeathEvent(stand, DamageSource.builder(DamageType.PLAYER_ATTACK).build(), List.of()));
        assertEquals(16.0D, player.getHealth(), 1e-6, "ArmorStand must not trigger mob-kill heal");

        // Capped at max health
        player.setHealth(19.5D);
        Zombie zombie2 = (Zombie) world.spawnEntity(new Location(world, 4, 64, 0), EntityType.ZOMBIE);
        zombie2.setKiller(player);
        callListener(EntityDeathEvent.getHandlerList(), DevourerHelmetListener.class,
                new EntityDeathEvent(zombie2, DamageSource.builder(DamageType.PLAYER_ATTACK).build(), List.of()));
        assertEquals(20.0D, player.getHealth(), 1e-6);
    }

    @Test
    void hungerExhaustionDoublesOnlyWhenWornAndEnabled() throws Exception {
        PlayerMock player = this.server.addPlayer("Hungry");

        // Without helmet: unchanged
        EntityExhaustionEvent withoutHelmet = new EntityExhaustionEvent(
                player, EntityExhaustionEvent.ExhaustionReason.SPRINT, 0.5F);
        callListener(EntityExhaustionEvent.getHandlerList(), DevourerHelmetListener.class, withoutHelmet);
        assertEquals(0.5F, withoutHelmet.getExhaustion(), 1e-6F);

        // With helmet: doubled
        player.getInventory().setHelmet(this.plugin.items.devourerHelmet());
        EntityExhaustionEvent withHelmet = new EntityExhaustionEvent(
                player, EntityExhaustionEvent.ExhaustionReason.SPRINT, 0.5F);
        callListener(EntityExhaustionEvent.getHandlerList(), DevourerHelmetListener.class, withHelmet);
        assertEquals(1.0F, withHelmet.getExhaustion(), 1e-6F);

        // With kill switch disabled: unchanged
        this.plugin.disabledAbilities.add(FokendLegendaryWepons.ID_DEVOURER_HELMET);
        EntityExhaustionEvent disabled = new EntityExhaustionEvent(
                player, EntityExhaustionEvent.ExhaustionReason.SPRINT, 0.5F);
        callListener(EntityExhaustionEvent.getHandlerList(), DevourerHelmetListener.class, disabled);
        assertEquals(0.5F, disabled.getExhaustion(), 1e-6F);
    }

    @Test
    void devourConsumesExactlyOneFoodFromStackAndGrantsSaturationTwo() throws Exception {
        PlayerMock player = this.server.addPlayer("Eater");
        player.setGameMode(GameMode.SURVIVAL);
        player.getInventory().setHelmet(this.plugin.items.devourerHelmet());
        player.getInventory().setItem(0, new ItemStack(Material.COOKED_BEEF, 16));

        callListener(EntityDamageEvent.getHandlerList(), DevourerHelmetListener.class, damageEvent(player, 2.0D));

        ItemStack remaining = player.getInventory().getItem(0);
        assertNotNull(remaining);
        assertEquals(15, remaining.getAmount(), "must consume exactly 1 unit from stack");

        PotionEffect sat = player.getPotionEffect(PotionEffectType.SATURATION);
        assertNotNull(sat);
        assertEquals(1, sat.getAmplifier(), "Saturation II has amplifier 1");
        assertEquals(300, sat.getDuration(), "15 seconds = 300 ticks");

        // Second hit within 5s cooldown must NOT consume another item
        callListener(EntityDamageEvent.getHandlerList(), DevourerHelmetListener.class, damageEvent(player, 2.0D));
        assertEquals(15, player.getInventory().getItem(0).getAmount(), "cooldown must block rapid re-trigger");
    }

    @Test
    void devourConsumesDiamondPlusWeaponForStrengthThree() throws Exception {
        PlayerMock player = this.server.addPlayer("Fighter");
        player.setGameMode(GameMode.SURVIVAL);
        player.getInventory().setHelmet(this.plugin.items.devourerHelmet());
        player.getInventory().setItem(3, new ItemStack(Material.DIAMOND_SWORD, 1));

        callListener(EntityDamageEvent.getHandlerList(), DevourerHelmetListener.class, damageEvent(player, 2.0D));

        assertNull(player.getInventory().getItem(3), "single weapon slot must be cleared cleanly");
        PotionEffect str = player.getPotionEffect(PotionEffectType.STRENGTH);
        assertNotNull(str);
        assertEquals(2, str.getAmplifier(), "Strength III has amplifier 2");
        assertEquals(100, str.getDuration(), "5 seconds = 100 ticks");
    }

    @Test
    void devourConsumesDiamondPlusArmorForResistanceThree() throws Exception {
        PlayerMock player = this.server.addPlayer("Tank");
        player.setGameMode(GameMode.SURVIVAL);
        player.getInventory().setHelmet(this.plugin.items.devourerHelmet());
        player.getInventory().setItem(5, new ItemStack(Material.NETHERITE_CHESTPLATE, 1));

        callListener(EntityDamageEvent.getHandlerList(), DevourerHelmetListener.class, damageEvent(player, 2.0D));

        assertNull(player.getInventory().getItem(5));
        PotionEffect res = player.getPotionEffect(PotionEffectType.RESISTANCE);
        assertNotNull(res);
        assertEquals(2, res.getAmplifier(), "Resistance III has amplifier 2");
        assertEquals(100, res.getDuration(), "5 seconds = 100 ticks");
    }

    @Test
    void devourNeverEatsLegendariesEquippedArmorOffhandJunkOrIronGear() throws Exception {
        PlayerMock player = this.server.addPlayer("Protected");
        player.setGameMode(GameMode.SURVIVAL);
        player.getInventory().setHelmet(this.plugin.items.devourerHelmet());
        // Equipped armor + offhand food must NOT be touched
        player.getInventory().setChestplate(new ItemStack(Material.NETHERITE_CHESTPLATE));
        player.getInventory().setItemInOffHand(new ItemStack(Material.COOKED_BEEF, 8));
        // Main inventory contains only ineligible items + a legendary Netherite Sword
        player.getInventory().setItem(0, this.plugin.items.raBlade());
        player.getInventory().setItem(1, new ItemStack(Material.IRON_SWORD));
        player.getInventory().setItem(2, new ItemStack(Material.IRON_CHESTPLATE));
        player.getInventory().setItem(3, new ItemStack(Material.COBBLESTONE, 64));
        player.getInventory().setItem(4, new ItemStack(Material.SHULKER_BOX));
        player.getInventory().setItem(5, new ItemStack(Material.TOTEM_OF_UNDYING));

        callListener(EntityDamageEvent.getHandlerList(), DevourerHelmetListener.class, damageEvent(player, 2.0D));

        assertNotNull(player.getInventory().getItem(0), "legendary sword must never be eaten");
        assertEquals(FokendLegendaryWepons.ID_RA_BLADE, this.plugin.getId(player.getInventory().getItem(0)));
        assertNotNull(player.getInventory().getItem(1), "iron sword is below diamond tier");
        assertNotNull(player.getInventory().getItem(2), "iron armor is below diamond tier");
        assertNotNull(player.getInventory().getItem(3), "blocks must never be eaten");
        assertNotNull(player.getInventory().getItem(4), "shulker box must never be eaten");
        assertNotNull(player.getInventory().getItem(5), "totem must never be eaten");
        assertNotNull(player.getInventory().getChestplate(), "equipped armor must never be eaten");
        assertEquals(8, player.getInventory().getItemInOffHand().getAmount(), "offhand must never be eaten");
        assertFalse(this.plugin.cooldowns.isOnCooldown(player, "devourer_devour"),
                "cooldown must not start when nothing eligible was eaten");
    }

    @Test
    void devourSkipsZeroDamageLethalDamageAndCreativeMode() throws Exception {
        PlayerMock player = this.server.addPlayer("EdgeCases");
        player.setGameMode(GameMode.SURVIVAL);
        player.getInventory().setHelmet(this.plugin.items.devourerHelmet());
        player.getInventory().setItem(0, new ItemStack(Material.COOKED_BEEF, 5));

        // Zero damage
        callListener(EntityDamageEvent.getHandlerList(), DevourerHelmetListener.class, damageEvent(player, 0.0D));
        assertEquals(5, player.getInventory().getItem(0).getAmount());

        // Lethal blow
        player.setHealth(4.0D);
        callListener(EntityDamageEvent.getHandlerList(), DevourerHelmetListener.class, damageEvent(player, 6.0D));
        assertEquals(5, player.getInventory().getItem(0).getAmount());

        // Creative mode
        player.setHealth(20.0D);
        player.setGameMode(GameMode.CREATIVE);
        callListener(EntityDamageEvent.getHandlerList(), DevourerHelmetListener.class, damageEvent(player, 2.0D));
        assertEquals(5, player.getInventory().getItem(0).getAmount());
    }

    @Test
    void adminCommandGivesHelmetAndKillSwitchWorks() {
        PlayerMock admin = this.server.addPlayer("Admin");
        admin.setOp(true);

        admin.performCommand("legendary devourer_helmet");
        boolean found = false;
        for (ItemStack item : admin.getInventory().getContents()) {
            if (this.plugin.isLegendary(item, FokendLegendaryWepons.ID_DEVOURER_HELMET)) {
                found = true;
                break;
            }
        }
        assertTrue(found, "/legendary devourer_helmet must give the helmet");

        admin.performCommand("legendary disable devourer_helmet");
        assertTrue(this.plugin.abilityDisabled(null, FokendLegendaryWepons.ID_DEVOURER_HELMET));
        admin.performCommand("legendary enable devourer_helmet");
        assertFalse(this.plugin.abilityDisabled(null, FokendLegendaryWepons.ID_DEVOURER_HELMET));
    }

    @Test
    void dispenserCannotConsumeLegendaryCarvedPumpkinHelmet() throws Exception {
        World world = this.server.addSimpleWorld("world");
        ItemStack helmet = this.plugin.items.devourerHelmet();
        BlockDispenseEvent legendaryDispense = new BlockDispenseEvent(
                world.getBlockAt(0, 64, 0), helmet, new Vector(0, 0, 1));
        callListener(BlockDispenseEvent.getHandlerList(), ItemProtectionListener.class, legendaryDispense);
        assertTrue(legendaryDispense.isCancelled(), "dispenser must not dispense legendary carved pumpkin");

        BlockDispenseEvent vanillaDispense = new BlockDispenseEvent(
                world.getBlockAt(0, 64, 0), new ItemStack(Material.CARVED_PUMPKIN), new Vector(0, 0, 1));
        callListener(BlockDispenseEvent.getHandlerList(), ItemProtectionListener.class, vanillaDispense);
        assertFalse(vanillaDispense.isCancelled(), "vanilla carved pumpkin dispensing stays unaffected");
    }

    @Test
    void hugeConfigDurationClampsInsteadOfOverflowingToNegative() throws Exception {
        PlayerMock player = this.server.addPlayer("OverflowGuard");
        player.setGameMode(GameMode.SURVIVAL);
        player.getInventory().setHelmet(this.plugin.items.devourerHelmet());
        player.getInventory().setItem(0, new ItemStack(Material.COOKED_BEEF, 2));
        // > Integer.MAX_VALUE ticks (~200M seconds)
        this.plugin.getConfig().set("devourer_helmet.food_saturation_seconds", 200_000_000L);

        callListener(EntityDamageEvent.getHandlerList(), DevourerHelmetListener.class, damageEvent(player, 2.0D));

        PotionEffect sat = player.getPotionEffect(PotionEffectType.SATURATION);
        assertNotNull(sat);
        assertEquals(Integer.MAX_VALUE, sat.getDuration(), "duration must clamp to Integer.MAX_VALUE without overflow");
    }
}
