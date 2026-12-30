package fokend.legendaryweapons;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

class LegendStyleTest extends PluginTestBase {

    private List<ItemStack> all() {
        LegendaryItems i = this.plugin.items;
        return List.of(i.raBlade(), i.chaosBoomerang(), i.twinsSword(), i.magnet(), i.timeClock(), i.iceSpear(),
                i.wardenHelmet(), i.maskThompson(), i.defaultMask(), i.soulBow(), ScalesOfFateListener.createScales(this.plugin),
                i.devourerHelmet(), DeathNoteListener.create(this.plugin), ScalesOfFateListener.createLightning(this.plugin),
                i.happyMask(), i.maskMace(), i.maskBlock(), i.iceSpearIce(), i.iceSpearSpike());
    }

    private static String text(Component c) {
        return PlainTextComponentSerializer.plainText().serialize(c);
    }

    private static List<String> lore(ItemStack item) {
        return item.getItemMeta().lore().stream().map(LegendStyleTest::text).toList();
    }

    /** The look 1.4.0 gave to an item. */
    private static void makeOld(ItemStack item, String name, String... above) {
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(name));
        List<Component> lore = new ArrayList<>();
        for (String s : above) lore.add(Component.text(s, NamedTextColor.GRAY));
        lore.add(Component.text("✦ ЛЕГЕНДАРНЫЙ АРТЕФАКТ ✦"));
        lore.add(Component.empty());
        lore.add(Component.text("старое описание"));
        meta.lore(lore);
        for (NamespacedKey k : List.copyOf(meta.getPersistentDataContainer().getKeys())) {
            if (k.getKey().equals("style_mark")) meta.getPersistentDataContainer().remove(k);
        }
        item.setItemMeta(meta);
    }

    @Test
    void everyLegendaryHasAShortReadableDescription() {
        for (ItemStack item : this.all()) {
            String id = this.plugin.getId(item);
            assertEquals(LegendStyle.title(id), text(item.getItemMeta().displayName()));
            for (String line : lore(item)) {
                assertTrue(line.length() <= 42, id + ": too long: " + line);
                assertFalse(line.contains("—"), id + ": " + line);
            }
        }
    }

    @Test
    void oldItemIsRefreshedAndKeepsWhatMatters() {
        ItemStack old = this.plugin.items.raBlade();
        makeOld(old, "☀ Гелиос, Клинок Бога Ра", "Притяжение II");
        ItemMeta m = old.getItemMeta();
        m.addEnchant(Enchantment.SHARPNESS, 7, true);
        old.setItemMeta(m);
        UUID uid = UUID.randomUUID();
        LegendStamp stamp = new LegendStamp(this.plugin);
        stamp.stamp(old, uid, 3);

        PlayerMock p = this.server.addPlayer();
        p.getInventory().setItem(4, old);
        this.server.getPluginManager().callEvent(new org.bukkit.event.player.PlayerJoinEvent(p, (Component) null));

        ItemStack now = p.getInventory().getItem(4);
        assertEquals("Клинок Ра", text(now.getItemMeta().displayName()));
        assertEquals("Притяжение II", lore(now).get(0));
        assertEquals("Легендарный меч", lore(now).get(1));
        assertFalse(lore(now).contains("старое описание"));
        assertEquals(7, now.getEnchantmentLevel(Enchantment.SHARPNESS));
        assertEquals(uid, stamp.uid(now));
        assertEquals(3, stamp.gen(now));
        assertEquals(1, now.getItemMeta().getAttributeModifiers(this.plugin.items.attackDamageAttribute()).size());
        assertFalse(this.plugin.style.apply(now), "a second pass changes nothing");
    }

    @Test
    void aNameChosenByAPlayerIsKept() {
        ItemStack old = this.plugin.items.magnet();
        makeOld(old, "Мой магнитик");
        assertTrue(this.plugin.style.apply(old));
        assertEquals("Мой магнитик", text(old.getItemMeta().displayName()));
        assertEquals("Легендарный магнит", lore(old).get(0));
    }

    @Test
    void coresAreNotTouchedBecauseRecipesMatchThemExactly() {
        for (ItemStack core : List.of(this.plugin.items.cbOrange(), this.plugin.items.cbPurple(), this.plugin.items.cbGreen())) {
            ItemStack before = core.clone();
            assertFalse(this.plugin.style.apply(core));
            assertEquals(before, core);
            assertEquals("✦ ЛЕГЕНДАРНЫЙ АРТЕФАКТ ✦", lore(core).get(0));
        }
    }

    @Test
    void cooldownsComeFromTheConfig() {
        assertTrue(lore(this.plugin.items.raBlade()).contains("ПКМ  Солнечный манекен  1 мин"));
        ItemStack held = this.plugin.items.raBlade();
        this.plugin.getConfig().set("cooldowns.ra_blade_spawn", 45);
        assertTrue(this.plugin.style.apply(held));
        assertTrue(lore(held).contains("ПКМ  Солнечный манекен  45 сек"));
    }

    @Test
    void deathNoteShowsRemainingWrites() {
        ItemStack note = DeathNoteListener.create(this.plugin);
        assertTrue(lore(note).contains("Записей осталось: 50 из 50"));
        ItemMeta m = note.getItemMeta();
        m.getPersistentDataContainer().set(new NamespacedKey(this.plugin, "dn_uses"), PersistentDataType.INTEGER, 12);
        assertTrue(this.plugin.style.apply(m, "death_note"));
        note.setItemMeta(m);
        assertTrue(lore(note).contains("Записей осталось: 12 из 50"));
    }

    @Test
    void framesAreOffUntilTheConfigTurnsThemOn() {
        // Checked on the meta itself: MockBukkit drops the tooltip style when an item is copied.
        ItemMeta bow = this.plugin.items.soulBow().getItemMeta();
        assertNull(bow.getTooltipStyle());
        this.plugin.getConfig().set("style.tooltip_frames", true);
        assertTrue(this.plugin.style.apply(bow, FokendLegendaryWepons.ID_SOUL_BOW));
        assertEquals(new NamespacedKey("legendary", "soul_bow"), bow.getTooltipStyle());
        this.plugin.getConfig().set("style.tooltip_frames", false);
        assertTrue(this.plugin.style.apply(bow, FokendLegendaryWepons.ID_SOUL_BOW));
        assertNull(bow.getTooltipStyle());
    }

    @Test
    void maskSwitchesNameWhenWornAndBack() {
        ItemStack mask = this.plugin.items.defaultMask();
        DefaultMaskListener l = new DefaultMaskListener(this.plugin);
        l.applyMaskAppearance(mask, true);
        assertEquals("Счастливая Маска", text(mask.getItemMeta().displayName()));
        l.applyMaskAppearance(mask, false);
        assertEquals("Маска Хаоса", text(mask.getItemMeta().displayName()));
    }

    @Test
    void dumpForPreview() throws Exception {
        String out = System.getProperty("style.dump");
        if (out == null) return;
        StringBuilder sb = new StringBuilder();
        for (ItemStack item : this.all()) {
            ItemMeta m = item.getItemMeta();
            assertNotNull(m);
            sb.append(this.plugin.getId(item)).append('\n');
            var gson = net.kyori.adventure.text.serializer.gson.GsonComponentSerializer.gson();
            sb.append(gson.serialize(m.displayName())).append('\n');
            for (Component c : m.lore()) sb.append(gson.serialize(c)).append('\n');
            sb.append('\n');
        }
        java.nio.file.Files.writeString(java.nio.file.Path.of(out), sb);
    }
}
