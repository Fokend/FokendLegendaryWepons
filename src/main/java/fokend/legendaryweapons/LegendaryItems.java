package fokend.legendaryweapons;

import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.attribute.AttributeModifier.Operation;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;

/** Builds every legendary item: name, lore, model data, id stamp and base damage. */
final class LegendaryItems {
    private final FokendLegendaryWepons plugin;

    LegendaryItems(FokendLegendaryWepons plugin) {
        this.plugin = plugin;
    }

    Attribute attackDamageAttribute() {
        Attribute attr = Registry.ATTRIBUTE.get(NamespacedKey.minecraft("attack_damage"));
        return attr != null ? attr : Registry.ATTRIBUTE.get(NamespacedKey.minecraft("generic.attack_damage"));
    }

    void applyBaseDamage(ItemStack item, double amount, String id) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            Attribute attr = this.attackDamageAttribute();
            if (attr != null) {
                AttributeModifier mod = new AttributeModifier(
                        new NamespacedKey(this.plugin, "legendary_dmg_" + id),
                        amount,
                        Operation.ADD_NUMBER,
                        EquipmentSlotGroup.MAINHAND);
                meta.addAttributeModifier(attr, mod);
                item.setItemMeta(meta);
            }
        }
    }

    void setLore(ItemMeta meta, String... lines) {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.text("✦ ЛЕГЕНДАРНЫЙ АРТЕФАКТ ✦", NamedTextColor.LIGHT_PURPLE)
                .decorate(TextDecoration.BOLD)
                .decoration(TextDecoration.ITALIC, false));
        lore.add(Component.empty());

        for (String line : lines) {
            if (line.isEmpty()) {
                lore.add(Component.empty());
            } else if (line.startsWith("~")) {
                lore.add(Component.text(line.substring(1))
                        .color(NamedTextColor.DARK_PURPLE)
                        .decoration(TextDecoration.ITALIC, true));
            } else if (line.startsWith("#")) {
                lore.add(Component.text(line.substring(1))
                        .color(NamedTextColor.LIGHT_PURPLE)
                        .decorate(TextDecoration.BOLD)
                        .decoration(TextDecoration.ITALIC, false));
            } else {
                lore.add(Component.text(line)
                        .color(NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false));
            }
        }
        meta.lore(lore);
    }

    @SuppressWarnings("deprecation")
    void applyCustomModelData(ItemMeta meta, int cmd) {
        // Both the legacy integer and the 1.21.4+ component, so old and new resource packs match.
        meta.setCustomModelData(cmd);
        CustomModelDataComponent comp = meta.getCustomModelDataComponent();
        comp.setFloats(List.of((float) cmd));
        meta.setCustomModelDataComponent(comp);
    }

    /** A crafting core. Its name and lore are part of the recipes, see {@link LegendStyle}. */
    private ItemStack core(Material mat, int cmd, String id, String title) {
        ItemStack item = this.plainBase(mat, cmd, id);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(this.plugin.mm.deserialize(title).decoration(TextDecoration.ITALIC, false));
        item.setItemMeta(meta);
        return item;
    }

    /** A legendary item with the look from {@link LegendStyle}. */
    ItemStack base(Material mat, int cmd, String id, boolean applySwordDamage) {
        ItemStack item = this.plainBase(mat, cmd, id);
        this.plugin.style.apply(item);
        if (applySwordDamage) {
            this.applyBaseDamage(item, 4.0D, id);
        }
        return item;
    }

    private ItemStack plainBase(Material mat, int cmd, String id) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        this.applyCustomModelData(meta, cmd);
        meta.setEnchantmentGlintOverride(Boolean.TRUE);
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        item.setItemMeta(meta);
        this.plugin.stampId(item, id);
        return item;
    }

    Material getSpearMaterial() {
        for (String name : List.of("NETHERITE_SPEAR", "TRIDENT", "NETHERITE_SWORD")) {
            try {
                return Material.valueOf(name);
            } catch (IllegalArgumentException ignored) {
            }
        }
        return Material.NETHERITE_SWORD;
    }

    ItemStack cbOrange() {
        ItemStack item = this.core(
                Material.COMMAND_BLOCK,
                FokendLegendaryWepons.CMD_CB_ORANGE,
                FokendLegendaryWepons.ID_CB_ORANGE,
                "<gradient:#FF8008:#FFC837><bold>✴ Импульсное Ядро Древних</bold></gradient>");
        ItemMeta meta = item.getItemMeta();
        this.setLore(
                meta,
                "~Сгусток первозданной энергии, пульсирующий в такт сердцу мира.",
                "",
                "#ПРИМЕНЕНИЕ",
                "Рецепты легендарных артефактов; наковальня:",
                "10% шанс повысить случайное зачарование на уровень.",
                "При неудаче теряется 80% оставшейся прочности.");
        item.setItemMeta(meta);
        return item;
    }

    ItemStack cbPurple() {
        ItemStack item = this.core(
                Material.REPEATING_COMMAND_BLOCK,
                FokendLegendaryWepons.CMD_CB_PURPLE,
                FokendLegendaryWepons.ID_CB_PURPLE,
                "<gradient:#8E2DE2:#4A00E0><bold>۞ Ядро Вечного Цикла</bold></gradient>");
        ItemMeta meta = item.getItemMeta();
        this.setLore(
                meta,
                "~Бесконечный вихрь хроно-материи, способный искажать реальность.",
                "",
                "#ПРИМЕНЕНИЕ",
                "Рецепты легендарных артефактов; наковальня:",
                "15% шанс повысить случайное зачарование на уровень.",
                "При неудаче теряется 80% оставшейся прочности.");
        item.setItemMeta(meta);
        return item;
    }

    ItemStack cbGreen() {
        ItemStack item = this.core(
                Material.CHAIN_COMMAND_BLOCK,
                FokendLegendaryWepons.CMD_CB_GREEN,
                FokendLegendaryWepons.ID_CB_GREEN,
                "<gradient:#11998e:#38ef7d><bold>❖ Цепное Ядро Сингулярности</bold></gradient>");
        ItemMeta meta = item.getItemMeta();
        this.setLore(
                meta,
                "~Холодный кристалл абсолютного порядка, связывающий стихии воедино.",
                "",
                "#ПРИМЕНЕНИЕ",
                "Рецепты легендарных артефактов; наковальня:",
                "17% шанс повысить случайное зачарование на уровень.",
                "При неудаче теряется 80% оставшейся прочности.");
        item.setItemMeta(meta);
        return item;
    }

    ItemStack raBlade() {
        return this.base(
                Material.NETHERITE_SWORD,
                FokendLegendaryWepons.CMD_RA_BLADE,
                FokendLegendaryWepons.ID_RA_BLADE, true);
    }

    ItemStack chaosBoomerang() {
        return this.base(
                Material.NETHERITE_SWORD,
                FokendLegendaryWepons.CMD_CHAOS_BOOMERANG,
                FokendLegendaryWepons.ID_CHAOS_BOOMERANG, true);
    }

    ItemStack wardenHelmet() {
        return this.base(
                Material.CARVED_PUMPKIN,
                FokendLegendaryWepons.CMD_WARDEN_HELMET,
                FokendLegendaryWepons.ID_WARDEN_HELMET, false);
    }

    ItemStack twinsSword() {
        return this.base(
                Material.NETHERITE_SWORD,
                FokendLegendaryWepons.CMD_TWINS_SWORD,
                FokendLegendaryWepons.ID_TWINS_SWORD, true);
    }

    ItemStack magnet() {
        return this.base(
                Material.NETHERITE_SWORD,
                FokendLegendaryWepons.CMD_MAGNET,
                FokendLegendaryWepons.ID_MAGNET, true);
    }

    ItemStack timeClock() {
        return this.base(
                Material.NETHERITE_SWORD,
                FokendLegendaryWepons.CMD_TIME_CLOCK,
                FokendLegendaryWepons.ID_TIME_CLOCK, true);
    }

    ItemStack iceSpear() {
        ItemStack item = this.base(
                this.getSpearMaterial(),
                FokendLegendaryWepons.CMD_ICE_SPEAR,
                FokendLegendaryWepons.ID_ICE_SPEAR, true);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            Enchantment lunge = Registry.ENCHANTMENT.get(NamespacedKey.minecraft("lunge"));
            if (lunge != null) {
                meta.addEnchant(lunge, 4, true);
            } else {
                meta.addEnchant(Enchantment.RIPTIDE, 4, true);
            }
        }
        item.setItemMeta(meta);
        return item;
    }

    ItemStack iceSpearIce() {
        return this.base(Material.NETHERITE_SWORD, FokendLegendaryWepons.CMD_ICE_SPEAR_ICE, FokendLegendaryWepons.ID_ICE_SPEAR_ICE, true);
    }

    ItemStack iceSpearSpike() {
        return this.base(Material.NETHERITE_SWORD, FokendLegendaryWepons.CMD_ICE_SPEAR_SPIKE, FokendLegendaryWepons.ID_ICE_SPEAR_SPIKE, true);
    }

    ItemStack defaultMask() {
        return this.base(
                Material.CARVED_PUMPKIN,
                FokendLegendaryWepons.CMD_DEFAULT_MASK,
                FokendLegendaryWepons.ID_DEFAULT_MASK, false);
    }

    ItemStack happyMask() {
        return this.base(
                Material.CARVED_PUMPKIN,
                FokendLegendaryWepons.CMD_HAPPY_MASK,
                FokendLegendaryWepons.ID_HAPPY_MASK, false);
    }

    ItemStack maskBlock() {
        return this.base(Material.CARVED_PUMPKIN, FokendLegendaryWepons.CMD_MASK_BLOCK, FokendLegendaryWepons.ID_MASK_BLOCK, false);
    }

    ItemStack maskMace() {
        return this.base(
                Material.MACE,
                FokendLegendaryWepons.CMD_MASK_MACE,
                FokendLegendaryWepons.ID_MASK_MACE, true);
    }

    ItemStack maskThompson() {
        return this.base(
                Material.NETHERITE_SWORD,
                FokendLegendaryWepons.CMD_MASK_TOMPSON,
                FokendLegendaryWepons.ID_MASK_TOMPSON, true);
    }

    ItemStack soulBow() {
        return this.base(
                Material.BOW,
                FokendLegendaryWepons.CMD_SOUL_BOW,
                FokendLegendaryWepons.ID_SOUL_BOW, false);
    }

    ItemStack devourerHelmet() {
        ItemStack item = this.base(
                Material.CARVED_PUMPKIN,
                FokendLegendaryWepons.CMD_DEVOURER_HELMET,
                FokendLegendaryWepons.ID_DEVOURER_HELMET, false);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setMaxStackSize(1);
            // Match netherite helmet armor stats natively on the item (no player-map attribute leaks).
            meta.addAttributeModifier(
                    Attribute.ARMOR,
                    new AttributeModifier(
                            new NamespacedKey(this.plugin, "devourer_armor"),
                            3.0D,
                            Operation.ADD_NUMBER,
                            EquipmentSlotGroup.HEAD));
            meta.addAttributeModifier(
                    Attribute.ARMOR_TOUGHNESS,
                    new AttributeModifier(
                            new NamespacedKey(this.plugin, "devourer_toughness"),
                            3.0D,
                            Operation.ADD_NUMBER,
                            EquipmentSlotGroup.HEAD));
            meta.addAttributeModifier(
                    Attribute.KNOCKBACK_RESISTANCE,
                    new AttributeModifier(
                            new NamespacedKey(this.plugin, "devourer_kb_res"),
                            0.1D,
                            Operation.ADD_NUMBER,
                            EquipmentSlotGroup.HEAD));
            item.setItemMeta(meta);
        }
        return item;
    }
}
