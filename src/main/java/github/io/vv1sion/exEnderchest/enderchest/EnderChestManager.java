package github.io.vv1sion.exEnderchest.enderchest;

import github.io.vv1sion.exEnderchest.ExEnderchest;
import github.io.vv1sion.exEnderchest.cache.EnderChestCache;
import github.io.vv1sion.exEnderchest.model.EnderChestData;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public final class EnderChestManager {

    public static final int SLOTS_PER_ROW = 9;
    public static final int VANILLA_ROWS = 3;
    public static final int MIN_ROWS = 1;
    public static final int MAX_ROWS = 6;

    private final ExEnderchest plugin;
    private final EnderChestCache cache;

    public EnderChestManager(ExEnderchest plugin, EnderChestCache cache) {
        this.plugin = plugin;
        this.cache = cache;
    }

    public int rows(Player player) {
        return cache.get(player.getUniqueId()).rows();
    }

    public boolean isMaxed(Player player) {
        return rows(player) >= MAX_ROWS;
    }

    public double nextRowPrice(Player player) {
        int rows = rows(player);
        if (rows >= MAX_ROWS) {
            return -1;
        }
        if (rows < VANILLA_ROWS) {
            return 0;
        }
        List<Double> prices = plugin.getConfig().getDoubleList("row-prices");
        int index = rows + 1 - VANILLA_ROWS - 1;
        return index < prices.size() ? prices.get(index) : -1;
    }

    public PurchaseResult buyNextRow(Player player) {
        double price = nextRowPrice(player);
        if (price < 0) {
            return PurchaseResult.MAXED;
        }
        if (price > 0) {
            Economy economy = plugin.getEconomy();
            if (economy == null) {
                return PurchaseResult.NO_ECONOMY;
            }
            if (!economy.has(player, price)) {
                return PurchaseResult.INSUFFICIENT_FUNDS;
            }
            if (!economy.withdrawPlayer(player, price).transactionSuccess()) {
                return PurchaseResult.INSUFFICIENT_FUNDS;
            }
        }
        setRows(player, rows(player) + 1);
        return PurchaseResult.SUCCESS;
    }

    public void setRows(Player player, int rows) {
        UUID id = player.getUniqueId();
        int clamped = Math.clamp(rows, MIN_ROWS, MAX_ROWS);
        cache.put(id, cache.get(id).withRows(clamped));
    }

    public void open(Player player) {
        EnderChestData data = cache.get(player.getUniqueId());
        int size = data.rows() * SLOTS_PER_ROW;

        var holder = new EnderChestHolder();
        Inventory inventory = Bukkit.createInventory(holder, size, plugin.getLanguage().component("enderchest.title"));
        holder.setInventory(inventory);

        ItemStack[] vanilla = player.getEnderChest().getContents();
        for (int slot = 0; slot < Math.min(size, vanilla.length); slot++) {
            inventory.setItem(slot, vanilla[slot]);
        }
        ItemStack[] extra = data.extraItems();
        for (int slot = vanilla.length; slot < size; slot++) {
            int extraIndex = slot - vanilla.length;
            if (extraIndex < extra.length) {
                inventory.setItem(slot, extra[extraIndex]);
            }
        }

        player.openInventory(inventory);
    }

    public void save(Player player, Inventory inventory) {
        ItemStack[] shown = inventory.getContents();
        ItemStack[] vanilla = player.getEnderChest().getContents();

        System.arraycopy(shown, 0, vanilla, 0, Math.min(shown.length, vanilla.length));
        player.getEnderChest().setContents(vanilla);

        UUID id = player.getUniqueId();
        EnderChestData data = cache.get(id);
        int shownExtra = Math.max(0, shown.length - vanilla.length);
        if (shownExtra == 0 && data.extraItems().length == 0) {
            return;
        }

        ItemStack[] merged = Arrays.copyOf(data.extraItems(), Math.max(data.extraItems().length, shownExtra));
        System.arraycopy(shown, vanilla.length, merged, 0, shownExtra);
        cache.put(id, new EnderChestData(data.rows(), merged));
    }

    public void evict(UUID playerId) {
        cache.evict(playerId);
    }
}
