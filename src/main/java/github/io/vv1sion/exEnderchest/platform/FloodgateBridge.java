package github.io.vv1sion.exEnderchest.platform;

import org.bukkit.entity.Player;
import org.geysermc.cumulus.form.Form;
import org.geysermc.floodgate.api.FloodgateApi;

public final class FloodgateBridge {

    private FloodgateBridge() {
    }

    public static boolean isBedrock(Player player) {
        return FloodgateApi.getInstance().isFloodgatePlayer(player.getUniqueId());
    }

    public static void send(Player player, Form form) {
        FloodgateApi.getInstance().sendForm(player.getUniqueId(), form);
    }
}
