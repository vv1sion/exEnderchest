package github.io.vv1sion.exEnderchest.model;

import github.io.vv1sion.exEnderchest.enderchest.EnderChestManager;
import org.bukkit.inventory.ItemStack;

public record EnderChestData(int rows, ItemStack[] extraItems) {

    public static EnderChestData fresh() {
        return new EnderChestData(EnderChestManager.VANILLA_ROWS, new ItemStack[0]);
    }

    public EnderChestData withRows(int newRows) {
        return new EnderChestData(newRows, extraItems);
    }
}
