package github.io.vv1sion.exEnderchest.text;

import github.io.vv1sion.exEnderchest.ExEnderchest;
import java.util.Locale;
import net.milkbowl.vault.economy.Economy;

public final class MoneyFormat {

    private MoneyFormat() {
    }

    public static String format(ExEnderchest plugin, double amount) {
        Economy economy = plugin.getEconomy();
        return economy != null ? economy.format(amount) : String.format(Locale.ROOT, "%.2f", amount);
    }
}
