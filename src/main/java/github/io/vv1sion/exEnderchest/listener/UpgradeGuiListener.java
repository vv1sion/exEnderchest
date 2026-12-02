package github.io.vv1sion.exEnderchest.listener;

import github.io.vv1sion.exEnderchest.ExEnderchest;
import github.io.vv1sion.exEnderchest.enderchest.PurchaseResult;
import github.io.vv1sion.exEnderchest.gui.UpgradeGui;
import github.io.vv1sion.exEnderchest.gui.UpgradeGuiHolder;
import github.io.vv1sion.exEnderchest.text.MoneyFormat;
import github.io.vv1sion.exEnderchest.util.Cooldown;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class UpgradeGuiListener implements Listener {

    private final ExEnderchest plugin;
    private final Cooldown buyCooldown;

    public UpgradeGuiListener(ExEnderchest plugin) {
        this.plugin = plugin;
        this.buyCooldown = new Cooldown(() -> plugin.getConfig().getLong("gui.buy-cooldown-ms", 1500));
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof UpgradeGuiHolder) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof UpgradeGuiHolder)) {
            return;
        }
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)
            || event.getClickedInventory() != event.getInventory()) {
            return;
        }

        switch (event.getRawSlot()) {
            case UpgradeGui.OPEN_SLOT -> {
                plugin.playSound(player, "sounds.click");
                player.getScheduler().run(plugin, task -> plugin.getEnderChestManager().open(player), null);
            }
            case UpgradeGui.BUY_SLOT -> buy(player);
            default -> {
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        buyCooldown.clear(event.getPlayer().getUniqueId());
    }

    private void buy(Player player) {
        var language = plugin.getLanguage();
        if (!buyCooldown.isReady(player.getUniqueId())) {
            player.sendMessage(language.component("messages.buy-cooldown",
                Placeholder.unparsed("seconds", String.valueOf(buyCooldown.remainingSeconds(player.getUniqueId())))));
            plugin.playSound(player, "sounds.denied");
            return;
        }
        buyCooldown.trigger(player.getUniqueId());

        var manager = plugin.getEnderChestManager();
        PurchaseResult result = manager.buyNextRow(player);
        player.sendMessage(language.component(result.messageKey(),
            Placeholder.unparsed("price", MoneyFormat.format(plugin, manager.nextRowPrice(player)))));
        plugin.playSound(player, result == PurchaseResult.SUCCESS ? "sounds.success" : "sounds.denied");
        UpgradeGui.open(plugin, player);
    }
}
