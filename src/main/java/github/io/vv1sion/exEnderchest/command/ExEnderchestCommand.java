package github.io.vv1sion.exEnderchest.command;

import github.io.vv1sion.exEnderchest.ExEnderchest;
import java.util.List;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

public final class ExEnderchestCommand implements CommandExecutor, TabCompleter {

    private static final String RELOAD_PERMISSION = "exenderchest.reload";

    private final ExEnderchest plugin;

    public ExEnderchestCommand(ExEnderchest plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission(RELOAD_PERMISSION)) {
            sender.sendMessage(plugin.getLanguage().component("messages.no-permission"));
            return true;
        }
        if (args.length != 1 || !args[0].equalsIgnoreCase("reload")) {
            sender.sendMessage(plugin.getLanguage().component("messages.usage"));
            return true;
        }
        plugin.reload();
        sender.sendMessage(plugin.getLanguage().component("messages.reloaded"));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1 && sender.hasPermission(RELOAD_PERMISSION) && "reload".startsWith(args[0].toLowerCase())) {
            return List.of("reload");
        }
        return List.of();
    }
}
