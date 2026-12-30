package fokend.legendaryweapons;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

/**
 * How a legendary looks: name, description and tooltip frame. Numbers in descriptions come from config.yml.
 *
 * <p>{@link #apply} also refreshes items made by older builds. It only touches the name, the lore and the
 * tooltip frame; enchantments, damage, the id and the chronicle stamp stay as they are. Crafting cores are
 * not styled here on purpose: recipes match them exactly, so a core with a different lore stops working.
 */
final class LegendStyle {
    private static final TextColor KIND = TextColor.color(0x8A8A99);
    private static final TextColor BODY = TextColor.color(0xB4B4C2);
    private static final TextColor COOLDOWN = TextColor.color(0x6F6F7D);
    private static final String OLD_HEADER = "✦ ЛЕГЕНДАРНЫЙ АРТЕФАКТ ✦";
    private static final String FRAME_NAMESPACE = "legendary";
    private static final String DEATH_NOTE = "death_note";
    private static final String FATE_SCALES = "fate_scales";
    private static final String FATE_LIGHTNING = "fate_lightning";

    /** Names given by older builds. Anything else on the item is a name somebody chose, and it is kept. */
    private static final Set<String> OLD_NAMES = Set.of(
            "☀ Гелиос, Клинок Бога Ра", "🌀 Потрошитель Бездны • Бумеранг Хаоса", "👁 Корона Глубин • Лик Хранителя",
            "⚔ Эхо Дуальности • Меч Близнецов", "🧲 Полюс Гравитации • Магнитник", "⏳ Хроносфера • Часы Вечности",
            "❄ Гласиус • Копьё Вечной Мерзлоты", "Лёд копья", "Морозные пики", "🎭 Лик Безумия • Маска Хаоса",
            "☺ Эйфория • Счастливая Маска", "Блок маски", "🔨 Крушитель Черепов • Молот Маски",
            "🔫 Гнев Чикаго • Парные Томпсоны", "👻 Шёпот Павших • Лук Душ", "🪖 Шлем Пожирателя",
            "☠ Тетрадь Смерти", "⚖ Весы Судьбы", "⚡ Молния Судьбы");

    private final FokendLegendaryWepons plugin;
    private final NamespacedKey markKey;

    LegendStyle(FokendLegendaryWepons plugin) {
        this.plugin = plugin;
        this.markKey = new NamespacedKey(plugin, "style_mark");
    }

    // ------------------------------------------------------------------ names

    /** Plain name used on the item, in /legends and in announcements. Null when the id has no style. */
    static String title(String id) {
        return switch (id) {
            case FokendLegendaryWepons.ID_RA_BLADE -> "Клинок Ра";
            case FokendLegendaryWepons.ID_CHAOS_BOOMERANG -> "Бумеранг Хаоса";
            case FokendLegendaryWepons.ID_TWINS_SWORD -> "Меч Близнецов";
            case FokendLegendaryWepons.ID_MAGNET -> "Магнитник";
            case FokendLegendaryWepons.ID_TIME_CLOCK -> "Хроносфера";
            case FokendLegendaryWepons.ID_ICE_SPEAR -> "Морозное копьё";
            case FokendLegendaryWepons.ID_WARDEN_HELMET -> "Корона Глубин";
            case FokendLegendaryWepons.ID_MASK_TOMPSON -> "Гнев Чикаго";
            case FokendLegendaryWepons.ID_DEFAULT_MASK -> "Маска Хаоса";
            case FokendLegendaryWepons.ID_SOUL_BOW -> "Лук Душ";
            case FATE_SCALES -> "Весы Судьбы";
            case FokendLegendaryWepons.ID_DEVOURER_HELMET -> "Шлем Пожирателя";
            case DEATH_NOTE -> "Тетрадь Смерти";
            case FATE_LIGHTNING -> "Молния Судьбы";
            case FokendLegendaryWepons.ID_HAPPY_MASK -> "Счастливая Маска";
            case FokendLegendaryWepons.ID_MASK_MACE -> "Молот Маски";
            case FokendLegendaryWepons.ID_MASK_BLOCK -> "Блок маски";
            case FokendLegendaryWepons.ID_ICE_SPEAR_ICE -> "Лёд копья";
            case FokendLegendaryWepons.ID_ICE_SPEAR_SPIKE -> "Морозные пики";
            default -> null;
        };
    }

    static TextColor accent(String id) {
        return TextColor.color(switch (id) {
            case FokendLegendaryWepons.ID_RA_BLADE -> 0xFFB52A;
            case FokendLegendaryWepons.ID_CHAOS_BOOMERANG -> 0xB46BFF;
            case FokendLegendaryWepons.ID_TWINS_SWORD -> 0x4A9DFF;
            case FokendLegendaryWepons.ID_MAGNET -> 0xFF5B6E;
            case FokendLegendaryWepons.ID_TIME_CLOCK -> 0xE0B85A;
            case FokendLegendaryWepons.ID_ICE_SPEAR, FokendLegendaryWepons.ID_ICE_SPEAR_ICE,
                 FokendLegendaryWepons.ID_ICE_SPEAR_SPIKE -> 0x7FD8FF;
            case FokendLegendaryWepons.ID_WARDEN_HELMET -> 0x2FD6C8;
            case FokendLegendaryWepons.ID_MASK_TOMPSON -> 0xFF8A3D;
            case FokendLegendaryWepons.ID_DEFAULT_MASK, FokendLegendaryWepons.ID_MASK_MACE,
                 FokendLegendaryWepons.ID_MASK_BLOCK -> 0xFF4D9D;
            case FokendLegendaryWepons.ID_HAPPY_MASK -> 0xB9E04A;
            case FokendLegendaryWepons.ID_SOUL_BOW -> 0x5CE6D6;
            case FATE_SCALES, FATE_LIGHTNING -> 0xFFF07A;
            case FokendLegendaryWepons.ID_DEVOURER_HELMET -> 0xFF6A3D;
            case DEATH_NOTE -> 0xE0455A;
            default -> 0xFFFFFF;
        });
    }

    static Component name(String id) {
        return Component.text(title(id), accent(id)).decoration(TextDecoration.BOLD, true)
                .decoration(TextDecoration.ITALIC, false);
    }

    private static String kind(String id) {
        return switch (id) {
            case FokendLegendaryWepons.ID_RA_BLADE, FokendLegendaryWepons.ID_TWINS_SWORD -> "Легендарный меч";
            case FokendLegendaryWepons.ID_CHAOS_BOOMERANG -> "Легендарный бумеранг";
            case FokendLegendaryWepons.ID_MAGNET -> "Легендарный магнит";
            case FokendLegendaryWepons.ID_TIME_CLOCK -> "Легендарные часы";
            case FokendLegendaryWepons.ID_ICE_SPEAR -> "Легендарное копьё";
            case FokendLegendaryWepons.ID_WARDEN_HELMET, FokendLegendaryWepons.ID_DEVOURER_HELMET -> "Легендарный шлем";
            case FokendLegendaryWepons.ID_MASK_TOMPSON -> "Легендарные автоматы";
            case FokendLegendaryWepons.ID_DEFAULT_MASK -> "Легендарная маска";
            case FokendLegendaryWepons.ID_SOUL_BOW -> "Легендарный лук";
            case FATE_SCALES -> "Легендарные весы";
            case DEATH_NOTE -> "Легендарная тетрадь";
            case FATE_LIGHTNING -> "Дар Весов Судьбы";
            default -> "Часть легенды";
        };
    }

    /** The frame drawn around the tooltip, one per legendary; see assets/legendary in the resource pack. */
    private static String frame(String id) {
        return switch (id) {
            case FokendLegendaryWepons.ID_ICE_SPEAR_ICE, FokendLegendaryWepons.ID_ICE_SPEAR_SPIKE -> FokendLegendaryWepons.ID_ICE_SPEAR;
            case FokendLegendaryWepons.ID_MASK_MACE, FokendLegendaryWepons.ID_MASK_BLOCK,
                 FokendLegendaryWepons.ID_HAPPY_MASK -> FokendLegendaryWepons.ID_DEFAULT_MASK;
            case FATE_LIGHTNING -> FATE_SCALES;
            default -> id;
        };
    }

    // ------------------------------------------------------------------ description

    /** Collects description lines: a quote, abilities ("key, name, cooldown" plus text) and a footer. */
    private final class Lines {
        final List<Component> out = new ArrayList<>();
        final TextColor accent;

        Lines(String id) {
            this.accent = accent(id);
            this.out.add(plain(kind(id), KIND));
        }

        Lines quote(String text) {
            this.out.add(Component.empty());
            this.out.add(Component.text(text, this.accent).decoration(TextDecoration.ITALIC, true));
            return this;
        }

        Lines ability(String key, String name, String cooldownKey, String... text) {
            this.out.add(Component.empty());
            Component head = plain(key, this.accent).append(Component.text("  " + name, NamedTextColor.WHITE));
            if (cooldownKey != null) {
                head = head.append(Component.text("  " + duration(plugin.balance.cooldownMs(cooldownKey)), COOLDOWN));
            }
            this.out.add(head);
            for (String s : text) {
                this.out.add(plain(" " + s, BODY));
            }
            return this;
        }

        Lines footer(String text) {
            this.out.add(Component.empty());
            this.out.add(plain(text, KIND));
            return this;
        }
    }

    private static Component plain(String text, TextColor color) {
        return Component.text(text, color).decoration(TextDecoration.ITALIC, false);
    }

    static String duration(long ms) {
        long seconds = Math.max(1L, Math.round(ms / 1000.0D));
        return seconds >= 60 && seconds % 60 == 0 ? seconds / 60 + " мин" : seconds + " сек";
    }

    private String num(String path) {
        double v = this.plugin.balance.getDouble(path);
        return v == Math.rint(v) ? String.valueOf((long) v) : String.valueOf(v);
    }

    List<Component> lore(String id, ItemMeta meta) {
        Lines l = new Lines(id);
        switch (id) {
            case FokendLegendaryWepons.ID_RA_BLADE -> l.quote("Внутри заперто солнце.")
                    .ability("ПКМ", "Солнечный манекен", "ra_blade_spawn",
                            "Бьёшь манекен, а больно",
                            "всем врагам в 10 блоках.",
                            "Стоит " + this.num("ra_blade.doll_lifetime_seconds") + " сек, ПКМ убирает его.");
            case FokendLegendaryWepons.ID_CHAOS_BOOMERANG -> l.quote("Сам выбирает, кого ударить.")
                    .ability("ПКМ", "Бросок", "chaos_boomerang",
                            "Скачет от врага к врагу,",
                            "от " + this.num("chaos_boomerang.min_bounces") + " до " + this.num("chaos_boomerang.max_bounces") + " отскоков.",
                            "С каждым бьёт больнее.");
            case FokendLegendaryWepons.ID_TWINS_SWORD -> l.quote("Замах один, удара два.")
                    .ability("ПКМ", "Близнец", "twins_summon",
                            "30 сек дерётся рядом с тобой",
                            "и добавляет " + this.num("twins_sword.damage_per_twin") + " урона к ударам.")
                    .ability("Удар", "Эхо", null,
                            Math.round(this.plugin.balance.getDouble("twins_sword.extra_hit_chance") * 100) + "% шанс ударить ещё раз.");
            case FokendLegendaryWepons.ID_MAGNET -> l.quote("Два полюса, и оба против них.")
                    .ability("ПКМ", "Притяжение", "magnet",
                            "Стягивает врагов в точку,",
                            "куда ты смотришь.")
                    .ability("Shift + ПКМ", "Отталкивание", "magnet",
                            "Раскидывает врагов",
                            "и отбивает снаряды.");
            case FokendLegendaryWepons.ID_TIME_CLOCK -> l.quote("Время идёт, пока ты разрешаешь.")
                    .ability("ЛКМ", "Запись", null,
                            "Запоминает 10 сек движений врага",
                            "и останавливает его до 3 мин.",
                            "Урона он в это время не получает.")
                    .ability("Колёсико", "Перемотка", null,
                            "Листает кадры, с Shift по 10.")
                    .ability("ПКМ", "Возврат", "time_clock",
                            "Пускает время с выбранного кадра.");
            case FokendLegendaryWepons.ID_ICE_SPEAR -> l.quote("Не тает даже в Незере.")
                    .ability("Shift + ПКМ", "Морозные пики", "ice_spear",
                            "Волна шипов вокруг тебя,",
                            "радиус " + this.num("ice_spear.radius") + " блоков.",
                            "Копьё должно быть в 1 слоте.")
                    .ability("Удар", "Заморозка", "ice_spear_freeze",
                            "Враг замирает на 3 сек.",
                            "Копьё должно быть во 2 слоте.");
            case FokendLegendaryWepons.ID_WARDEN_HELMET -> l.quote("Глаза тут не нужны.")
                    .ability("Надета", "Слух глубин", null,
                            "Ты слепнешь, но все существа",
                            "в 15 блоках светятся.",
                            "Вардены тебя не трогают.")
                    .ability("Shift + F", "Звуковой удар", "warden_boom",
                            "Луч на 32 блока, урон 10.",
                            "Можно и ПКМ пустой рукой.");
            case FokendLegendaryWepons.ID_MASK_TOMPSON -> l.quote("Переговоры прошли быстро.")
                    .ability("ПКМ", "Взрывная пуля", null,
                            "Урон 5 всем в 2 блоках.",
                            "Выстрел тратит 10 прочности.");
            case FokendLegendaryWepons.ID_DEFAULT_MASK -> l.quote("Наденешь, и она оживёт.")
                    .ability("Shift + F", "Молот", "mask_hammer",
                            "Удар на 5 блоков вокруг,",
                            "игрокам на 10 сердец.")
                    .ability("Надета", "Безумный бег", null,
                            this.num("default_mask.run_delay_seconds") + " сек в приседе, потом",
                            "+20% скорости на " + this.num("default_mask.run_linger_seconds") + " сек.")
                    .ability("Надета", "Парение", null,
                            "Выше 20 блоков не падаешь,",
                            "пока не посмотришь вниз.")
                    .ability("ПКМ в руке", "Томпсоны", null,
                            "Парный взрывной выстрел.");
            case FokendLegendaryWepons.ID_SOUL_BOW -> l.quote("Тетива помнит каждого.")
                    .ability("Убийство", "Похищение души", null,
                            "Убитый игрок остаётся без тела",
                            "и ничего не может делать.")
                    .ability("Выстрел", "Сила душ", null,
                            "Урон 5 и ещё 1 за каждую душу,",
                            "душ не больше " + this.num("soul_bow.max_souls") + ".",
                            "С полным запасом тратит одну.")
                    .ability("Shift + ЛКМ", "Поглощение", null,
                            "Съедаешь душу, +4 сердца.")
                    .ability("/revive ник", "Возвращение", null,
                            "Вернуть игрока за 5 сердец.",
                            "Умрёшь сам, вернутся все.");
            case FATE_SCALES -> l.quote("Пятьдесят на пятьдесят.")
                    .ability("Shift + ПКМ", "Верховный Суд", "fate_judgement",
                            "Следующий удар в " + this.num("scales_of_fate.judgement_multiplier") + " раза сильнее,",
                            "или он слабый, но отбрасывает.")
                    .ability("ЛКМ", "Плохая судьба", "fate_bad",
                            "Врагу случайный дебафф",
                            "или молния.")
                    .ability("ПКМ", "Хорошая судьба", "fate_good",
                            "Тебе баффы или Молния Судьбы",
                            "на " + this.num("scales_of_fate.lightning_lifetime_seconds") + " сек.");
            case FokendLegendaryWepons.ID_DEVOURER_HELMET -> l.quote("Он ел всё, что видел. И ещё голоден.")
                    .ability("Надет", "Броня", null,
                            "Защищает как незеритовый шлем.")
                    .ability("Надет", "Голод", null,
                            "Убил моба, вылечился на " + this.hearts("devourer_helmet.kill_heal") + ".",
                            "Сытость уходит в " + this.num("devourer_helmet.hunger_multiplier") + " раза быстрее.")
                    .ability("Тебя бьют", "Пожирание", "devourer_devour",
                            "Съедает случайную вещь у тебя:",
                            "еда: Сытость II, " + this.num("devourer_helmet.food_saturation_seconds") + " сек",
                            "оружие: Сила III, " + this.num("devourer_helmet.weapon_strength_seconds") + " сек",
                            "броня: Сопротивление III, " + this.num("devourer_helmet.armor_resistance_seconds") + " сек",
                            "Оружие и броня от алмазных.");
            case DEATH_NOTE -> {
                l.quote("Чьё имя здесь, тот умрёт.")
                        .ability("Запись", "Имя и время", null,
                                "Пишешь ник игрока или моба,",
                                "рядом можно время в тиках.",
                                "Без времени умрёт сразу.",
                                "Радиус " + this.num("death_note.kill_radius") + " блоков.")
                        .ability("Команды", "/godeye и /refusenote", null);
                Integer uses = meta == null ? null : meta.getPersistentDataContainer()
                        .get(new NamespacedKey(this.plugin, "dn_uses"), PersistentDataType.INTEGER);
                l.footer("Записей осталось: " + (uses == null ? 50 : uses) + " из 50");
            }
            case FATE_LIGHTNING -> l.quote("Повезло.")
                    .ability("Удар", "Разряд", null,
                            "Поджигает врага и бьёт молнией.",
                            "Исчезнет через " + this.num("scales_of_fate.lightning_lifetime_seconds") + " сек.");
            case FokendLegendaryWepons.ID_HAPPY_MASK -> l.quote("Улыбка не снимается.")
                    .ability("Надета", "Эйфория", null,
                            "Регенерация и ночное зрение.");
            case FokendLegendaryWepons.ID_MASK_MACE -> l.quote("С виду игрушечный.")
                    .footer("Им бьёт Маска Хаоса.");
            case FokendLegendaryWepons.ID_MASK_BLOCK -> l.footer("Кусок Маски Хаоса, сам ничего не делает.");
            case FokendLegendaryWepons.ID_ICE_SPEAR_ICE, FokendLegendaryWepons.ID_ICE_SPEAR_SPIKE ->
                    l.footer("Лёд Морозного копья, сам ничего не делает.");
            default -> {
                return List.of();
            }
        }
        if (LegendRegistry.ORDER.contains(id)) {
            l.footer("Одна на весь сервер.");
        }
        return l.out;
    }

    private String hearts(String path) {
        double h = this.plugin.balance.getDouble(path) / 2.0D;
        return (h == Math.rint(h) ? String.valueOf((long) h) : String.valueOf(h)) + (h == 1.0D ? " сердце" : " серд.");
    }

    // ------------------------------------------------------------------ applying

    /** Brings one item to the current look. Returns true when the item was changed. */
    boolean apply(ItemStack item) {
        String id = this.plugin.getId(item);
        if (id == null || title(id) == null) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        if (!this.apply(meta, id)) {
            return false;
        }
        item.setItemMeta(meta);
        return true;
    }

    /** Same as {@link #apply(ItemStack)} for code that is already editing the item's meta. */
    boolean apply(ItemMeta meta, String id) {
        boolean worn = FokendLegendaryWepons.ID_DEFAULT_MASK.equals(id) && meta.hasCustomModelData()
                && meta.getCustomModelData() == FokendLegendaryWepons.CMD_HAPPY_MASK;
        Component name = name(worn ? FokendLegendaryWepons.ID_HAPPY_MASK : id);
        List<Component> lore = this.lore(id, meta);
        boolean frames = this.plugin.getConfig().getBoolean("style.tooltip_frames", false);
        String mark = Integer.toHexString((name + "|" + lore + "|" + frames).hashCode());
        if (mark.equals(meta.getPersistentDataContainer().get(this.markKey, PersistentDataType.STRING))) {
            return false;
        }
        if (!meta.hasDisplayName() || this.isOurName(meta.displayName(), id)) {
            meta.displayName(name);
        }
        List<Component> all = new ArrayList<>(this.linesAbove(meta.lore(), id));
        all.addAll(lore);
        meta.lore(all);
        meta.setTooltipStyle(frames ? new NamespacedKey(FRAME_NAMESPACE, frame(id)) : null);
        meta.getPersistentDataContainer().set(this.markKey, PersistentDataType.STRING, mark);
        return true;
    }

    private boolean isOurName(Component current, String id) {
        String text = text(current);
        return OLD_NAMES.contains(text) || text.equals(title(id))
                || text.equals(title(FokendLegendaryWepons.ID_HAPPY_MASK));
    }

    /** Lines another plugin put above our description (FokendCustomEnchants does that) are kept. */
    private List<Component> linesAbove(List<Component> current, String id) {
        if (current != null) {
            for (int i = 0; i < current.size(); i++) {
                String s = text(current.get(i));
                if (s.equals(OLD_HEADER) || s.equals(kind(id))) {
                    return current.subList(0, i);
                }
            }
        }
        return List.of();
    }

    private static String text(Component c) {
        return PlainTextComponentSerializer.plainText().serialize(c);
    }
}
