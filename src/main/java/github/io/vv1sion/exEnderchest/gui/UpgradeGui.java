package github.io.vv1sion.exEnderchest.gui;

import github.io.vv1sion.exEnderchest.ExEnderchest;
import github.io.vv1sion.exEnderchest.enderchest.EnderChestManager;
import github.io.vv1sion.exEnderchest.platform.PlatformAdapter;
import github.io.vv1sion.exEnderchest.text.MoneyFormat;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public final class UpgradeGui {

    public static final int SIZE = 27;
    public static final int INFO_SLOT = 11;
    public static final int OPEN_SLOT = 13;
    public static final int BUY_SLOT = 15;

    private UpgradeGui() {
    }

    public static void open(ExEnderchest plugin, Player player) {
        if (PlatformAdapter.isBedrock(player)) {
            BedrockUpgradeForm.open(plugin, player);
            return;
        }

        var holder = new UpgradeGuiHolder();
        Inventory inventory = Bukkit.createInventory(holder, SIZE, plugin.getLanguage().component("gui.upgrade.title"));
        holder.setInventory(inventory);

        ItemStack filler = pane(plugin, Material.BLACK_STAINED_GLASS_PANE, "gui.upgrade.filler.name");
        ItemStack border = pane(plugin, Material.PURPLE_STAINED_GLASS_PANE, "gui.upgrade.border.name");
        for (int slot = 0; slot < SIZE; slot++) {
            boolean edge = slot < 9 || slot >= SIZE - 9 || slot % 9 == 0 || slot % 9 == 8;
            inventory.setItem(slot, edge ? border : filler);
        }

        inventory.setItem(INFO_SLOT, infoItem(plugin, player));
        inventory.setItem(OPEN_SLOT, openItem(plugin));
        inventory.setItem(BUY_SLOT, buyItem(plugin, player));

        player.openInventory(inventory);
        plugin.playSound(player, "sounds.open");
    }

    private static ItemStack pane(ExEnderchest plugin, Material material, String nameKey) {
        var item = new ItemStack(material);
        item.editMeta(meta -> meta.displayName(plugin.getLanguage().component(nameKey)));
        return item;
    }

    private static ItemStack infoItem(ExEnderchest plugin, Player player) {
        int rows = plugin.getEnderChestManager().rows(player);
        var item = new ItemStack(Material.ENDER_CHEST);
        item.editMeta(meta -> {
            meta.displayName(plugin.getLanguage().component("gui.upgrade.info.name"));
            meta.lore(plugin.getLanguage().componentList("gui.upgrade.info.lore",
                Placeholder.unparsed("rows", String.valueOf(rows)),
                Placeholder.unparsed("max", String.valueOf(EnderChestManager.MAX_ROWS)),
                Placeholder.unparsed("slots", String.valueOf(rows * EnderChestManager.SLOTS_PER_ROW)),
                Placeholder.component("bar", progressBar(plugin, rows))));
        });
        return item;
    }

    private static Component progressBar(ExEnderchest plugin, int rows) {
        Component bar = Component.empty();
        for (int row = 1; row <= EnderChestManager.MAX_ROWS; row++) {
            bar = bar.append(plugin.getLanguage().component(row <= rows ? "gui.upgrade.bar.owned" : "gui.upgrade.bar.locked"));
        }
        return bar;
    }

    private static ItemStack openItem(ExEnderchest plugin) {
        var item = new ItemStack(Material.ENDER_EYE);
        item.editMeta(meta -> {
            meta.displayName(plugin.getLanguage().component("gui.upgrade.open.name"));
            meta.lore(plugin.getLanguage().componentList("gui.upgrade.open.lore"));
        });
        return item;
    }

    private static ItemStack buyItem(ExEnderchest plugin, Player player) {
        var manager = plugin.getEnderChestManager();
        if (manager.isMaxed(player)) {
            var item = new ItemStack(Material.BARRIER);
            item.editMeta(meta -> {
                meta.displayName(plugin.getLanguage().component("gui.upgrade.maxed.name"));
                meta.lore(plugin.getLanguage().componentList("gui.upgrade.maxed.lore"));
            });
            return item;
        }

        double price = manager.nextRowPrice(player);
        double balance = plugin.getEconomy() != null ? plugin.getEconomy().getBalance(player) : 0;
        boolean affordable = price <= 0 || balance >= price;
        String key = affordable ? "gui.upgrade.buy" : "gui.upgrade.buy-unaffordable";

        var item = new ItemStack(affordable ? Material.LIME_DYE : Material.RED_DYE);
        item.editMeta(meta -> {
            meta.displayName(plugin.getLanguage().component(key + ".name"));
            meta.lore(plugin.getLanguage().componentList(key + ".lore",
                Placeholder.unparsed("price", MoneyFormat.format(plugin, price)),
                Placeholder.unparsed("balance", MoneyFormat.format(plugin, balance))));
        });
        return item;
    }
}
