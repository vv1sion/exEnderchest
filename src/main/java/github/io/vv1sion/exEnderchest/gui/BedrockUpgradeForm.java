package github.io.vv1sion.exEnderchest.gui;

import github.io.vv1sion.exEnderchest.ExEnderchest;
import github.io.vv1sion.exEnderchest.enderchest.EnderChestManager;
import github.io.vv1sion.exEnderchest.enderchest.PurchaseResult;
import github.io.vv1sion.exEnderchest.platform.FloodgateBridge;
import github.io.vv1sion.exEnderchest.text.MoneyFormat;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.geysermc.cumulus.form.SimpleForm;

final class BedrockUpgradeForm {

    private BedrockUpgradeForm() {
    }

    static void open(ExEnderchest plugin, Player player) {
        var manager = plugin.getEnderChestManager();
        var language = plugin.getLanguage();
        boolean maxed = manager.isMaxed(player);
        double price = manager.nextRowPrice(player);
        int rows = manager.rows(player);
        double balance = plugin.getEconomy() != null ? plugin.getEconomy().getBalance(player) : 0;

        TagResolver[] placeholders = {
            Placeholder.unparsed("rows", String.valueOf(rows)),
            Placeholder.unparsed("max", String.valueOf(EnderChestManager.MAX_ROWS)),
            Placeholder.unparsed("slots", String.valueOf(rows * EnderChestManager.SLOTS_PER_ROW)),
            Placeholder.unparsed("price", MoneyFormat.format(plugin, price)),
            Placeholder.unparsed("balance", MoneyFormat.format(plugin, balance))
        };

        var form = SimpleForm.builder()
            .title(language.plain("bedrock.title"))
            .content(language.plain(maxed ? "bedrock.content" : "bedrock.content-next", placeholders))
            .button(language.plain("bedrock.open"));
        if (!maxed) {
            form.button(language.plain("bedrock.buy", placeholders));
        }
        form.button(language.plain("bedrock.close"));

        int openButton = 0;
        int buyButton = maxed ? -1 : 1;
        form.validResultHandler(response -> player.getScheduler().run(plugin, task -> {
            int clicked = response.clickedButtonId();
            if (clicked == openButton) {
                plugin.playSound(player, "sounds.click");
                manager.open(player);
            } else if (clicked == buyButton) {
                PurchaseResult result = manager.buyNextRow(player);
                player.sendMessage(language.component(result.messageKey(),
                    Placeholder.unparsed("price", MoneyFormat.format(plugin, manager.nextRowPrice(player)))));
                plugin.playSound(player, result == PurchaseResult.SUCCESS ? "sounds.success" : "sounds.denied");
                open(plugin, player);
            }
        }, null));

        FloodgateBridge.send(player, form.build());
    }
}
