package github.io.vv1sion.exEnderchest.command;

import github.io.vv1sion.exEnderchest.ExEnderchest;
import github.io.vv1sion.exEnderchest.enderchest.EnderChestManager;
import github.io.vv1sion.exEnderchest.gui.UpgradeGui;
import github.io.vv1sion.exEnderchest.util.Cooldown;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public final class EnderChestSlotsCommand implements CommandExecutor, TabCompleter {

    private static final String CHANGE_ROW_PERMISSION = "exenderchest.admin.changerow";

    private final ExEnderchest plugin;
    private final Cooldown setCooldown;

    public EnderChestSlotsCommand(ExEnderchest plugin) {
        this.plugin = plugin;
        this.setCooldown = new Cooldown(() -> plugin.getConfig().getLong("gui.set-cooldown-ms", 3000));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("set")) {
            return handleSet(sender, args);
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage(plugin.getLanguage().component("messages.players-only"));
            return true;
        }
        UpgradeGui.open(plugin, player);
        return true;
    }

    private boolean handleSet(CommandSender sender, String[] args) {
        var language = plugin.getLanguage();
        if (!sender.hasPermission(CHANGE_ROW_PERMISSION)) {
            sender.sendMessage(language.component("messages.no-permission"));
            return true;
        }
        if (args.length != 3) {
            sender.sendMessage(language.component("messages.usage-set"));
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage(language.component("messages.player-not-found", Placeholder.unparsed("player", args[1])));
            return true;
        }

        int rows;
        try {
            rows = Integer.parseInt(args[2]);
        } catch (NumberFormatException e) {
            sender.sendMessage(language.component("messages.invalid-number"));
            return true;
        }
        if (rows < EnderChestManager.MIN_ROWS || rows > EnderChestManager.MAX_ROWS) {
            sender.sendMessage(language.component("messages.rows-range",
                Placeholder.unparsed("min", String.valueOf(EnderChestManager.MIN_ROWS)),
                Placeholder.unparsed("max", String.valueOf(EnderChestManager.MAX_ROWS))));
            return true;
        }

        if (sender instanceof Player player) {
            if (!setCooldown.isReady(player.getUniqueId())) {
                sender.sendMessage(language.component("messages.set-cooldown",
                    Placeholder.unparsed("seconds", String.valueOf(setCooldown.remainingSeconds(player.getUniqueId())))));
                return true;
            }
            setCooldown.trigger(player.getUniqueId());
        }

        plugin.getEnderChestManager().setRows(target, rows);
        sender.sendMessage(language.component("messages.set-success",
            Placeholder.unparsed("player", target.getName()),
            Placeholder.unparsed("rows", String.valueOf(rows))));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission(CHANGE_ROW_PERMISSION)) {
            return List.of();
        }
        return switch (args.length) {
            case 1 -> filter(List.of("set"), args[0]);
            case 2 -> args[0].equalsIgnoreCase("set")
                ? filter(Bukkit.getOnlinePlayers().stream().map(Player::getName).toList(), args[1])
                : List.of();
            case 3 -> args[0].equalsIgnoreCase("set")
                ? filter(IntStream.rangeClosed(EnderChestManager.MIN_ROWS, EnderChestManager.MAX_ROWS)
                    .mapToObj(String::valueOf).toList(), args[2])
                : List.of();
            default -> List.of();
        };
    }

    private List<String> filter(List<String> options, String prefix) {
        var result = new ArrayList<String>();
        for (String option : options) {
            if (option.toLowerCase().startsWith(prefix.toLowerCase())) {
                result.add(option);
            }
        }
        return result;
    }
}
