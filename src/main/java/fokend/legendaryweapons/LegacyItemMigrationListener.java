package fokend.legendaryweapons;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

// чинит вещи из старых версий, где я ещё не умел кодить. сейчас тоже не очень но лучше
final class LegacyItemMigrationListener implements Listener {
    private final FokendLegendaryWepons plugin;

    LegacyItemMigrationListener(FokendLegendaryWepons plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onJoin(PlayerJoinEvent e) {
        this.refresh(e.getPlayer());
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onOpen(InventoryOpenEvent e) {
        this.migrate(e.getInventory());
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent e) {
        ItemStack stack = e.getItem().getItemStack();
        if (e.getEntity() instanceof Player && this.plugin.style.apply(stack)) {
            e.getItem().setItemStack(stack);
        }
    }

    void refresh(Player p) {
        this.migrate(p.getInventory());
        this.migrate(p.getEnderChest());
    }

    private void migrate(Inventory inv) {
        ItemStack[] contents = inv.getContents();
        int changed = 0;
        for (int i = 0; i < contents.length; i++) {
            ItemStack item = contents[i];
            boolean migrated = this.plugin.migrateLegacyId(item);
            boolean restyled = this.plugin.style.apply(item);
            if (migrated || restyled) {
                inv.setItem(i, item);
            }
            if (migrated) {
                changed++;
            }
        }
        if (changed > 0) {
            this.plugin.getLogger().info("Migrated " + changed + " legendary item(s) to the current id key");
        }
    }
}
