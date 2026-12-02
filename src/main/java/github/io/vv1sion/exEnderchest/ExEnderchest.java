package github.io.vv1sion.exEnderchest;

import github.io.vv1sion.exEnderchest.cache.EnderChestCache;
import github.io.vv1sion.exEnderchest.command.EnderChestSlotsCommand;
import github.io.vv1sion.exEnderchest.command.ExEnderchestCommand;
import github.io.vv1sion.exEnderchest.config.ConfigUpdater;
import github.io.vv1sion.exEnderchest.enderchest.EnderChestManager;
import github.io.vv1sion.exEnderchest.listener.EnderChestListener;
import github.io.vv1sion.exEnderchest.listener.UpgradeGuiListener;
import github.io.vv1sion.exEnderchest.platform.PlatformAdapter;
import github.io.vv1sion.exEnderchest.storage.EnderChestStorage;
import github.io.vv1sion.exEnderchest.text.Language;
import net.milkbowl.vault.economy.Economy;
import org.bstats.bukkit.Metrics;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public final class ExEnderchest extends JavaPlugin {

    private static final int BSTATS_PLUGIN_ID = 35352;

    private Language language;
    private EnderChestManager enderChestManager;
    private Economy economy;

    @Override
    public void onEnable() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            getLogger().severe("Vault not found - exEnderchest requires Vault for economy support. Disabling.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        ConfigUpdater.update(this, "config.yml");
        saveDefaultConfig();
        reloadConfig();

        language = new Language(this);
        enderChestManager = new EnderChestManager(this, new EnderChestCache(new EnderChestStorage(getDataFolder())));

        getServer().getPluginManager().registerEvents(new EnderChestListener(this), this);
        getServer().getPluginManager().registerEvents(new UpgradeGuiListener(this), this);

        var slotsCommand = new EnderChestSlotsCommand(this);
        var command = requireCommand("enderchestslots");
        command.setExecutor(slotsCommand);
        command.setTabCompleter(slotsCommand);
        var mainCommand = new ExEnderchestCommand(this);
        var exCommand = requireCommand("exenderchest");
        exCommand.setExecutor(mainCommand);
        exCommand.setTabCompleter(mainCommand);

        new Metrics(this, BSTATS_PLUGIN_ID);
    }

    public void reload() {
        ConfigUpdater.update(this, "config.yml");
        reloadConfig();
        language.reload();
    }

    public void playSound(Player player, String configPath) {
        PlatformAdapter.play(player, getConfig().getString(configPath, ""), 1f, 1f);
    }

    public Language getLanguage() {
        return language;
    }

    public EnderChestManager getEnderChestManager() {
        return enderChestManager;
    }

    public Economy getEconomy() {
        if (economy == null) {
            RegisteredServiceProvider<Economy> provider = getServer().getServicesManager().getRegistration(Economy.class);
            if (provider != null) {
                economy = provider.getProvider();
            }
        }
        return economy;
    }

    private PluginCommand requireCommand(String name) {
        PluginCommand command = getCommand(name);
        if (command == null) {
            throw new IllegalStateException("Command '" + name + "' is not declared in plugin.yml");
        }
        return command;
    }
}
