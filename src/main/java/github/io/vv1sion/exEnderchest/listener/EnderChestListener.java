package github.io.vv1sion.exEnderchest.listener;

import github.io.vv1sion.exEnderchest.ExEnderchest;
import github.io.vv1sion.exEnderchest.enderchest.EnderChestHolder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;

public final class EnderChestListener implements Listener {

    private final ExEnderchest plugin;

    public EnderChestListener(ExEnderchest plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND || event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        var block = event.getClickedBlock();
        if (block == null || block.getType() != Material.ENDER_CHEST) {
            return;
        }
        Player player = event.getPlayer();
        if (player.isSneaking() && !player.getInventory().getItemInMainHand().isEmpty()) {
            return;
        }
        if (event.useInteractedBlock() == Event.Result.DENY) {
            return;
        }

        event.setCancelled(true);
        plugin.playSound(player, "sounds.open");
        plugin.getEnderChestManager().open(player);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onOpen(InventoryOpenEvent event) {
        if (!(event.getPlayer() instanceof Player player)
            || event.getInventory().getType() != InventoryType.ENDER_CHEST
            || !event.getInventory().equals(player.getEnderChest())) {
            return;
        }

        event.setCancelled(true);
        player.getScheduler().run(plugin, task -> plugin.getEnderChestManager().open(player), null);
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (event.getInventory().getHolder() instanceof EnderChestHolder
            && event.getPlayer() instanceof Player player) {
            plugin.getEnderChestManager().save(player, event.getInventory());
            plugin.playSound(player, "sounds.close");
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        plugin.getEnderChestManager().evict(event.getPlayer().getUniqueId());
    }
}
