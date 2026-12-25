package fr.interactivegames.incomingnotifications.notification;

import fr.interactivegames.incomingnotifications.config.ConfigManager;
import fr.interactivegames.incomingnotifications.config.NotificationTemplate;
import fr.interactivegames.incomingnotifications.config.NotificationType;
import fr.interactivegames.incomingnotifications.economy.Transaction;
import fr.interactivegames.incomingnotifications.economy.TransactionType;
import fr.interactivegames.incomingnotifications.hooks.PlaceholderAPIHook;
import fr.interactivegames.incomingnotifications.hooks.VaultHook;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.math.BigDecimal;

public final class NotificationService {

    private final ConfigManager config;
    private final VaultHook vault;
    private final ActionBarManager actionBarManager;
    private final PlaceholderAPIHook placeholders;

    /**
     * @param placeholders null when PlaceholderAPI is not installed
     */
    public NotificationService(ConfigManager config, VaultHook vault, ActionBarManager actionBarManager, PlaceholderAPIHook placeholders) {
        this.config = config;
        this.vault = vault;
        this.actionBarManager = actionBarManager;
        this.placeholders = placeholders;
    }

    public void send(Player player, Transaction transaction) {
        NotificationTemplate template = resolveTemplate(transaction);
        if (template == null) {
            return;
        }

        String text = render(player, template, transaction);
        if (template.type() == NotificationType.ACTIONBAR) {
            actionBarManager.show(player, text, template.duration());
        } else {
            player.sendMessage(text);
        }
    }

    private NotificationTemplate resolveTemplate(Transaction transaction) {
        NotificationTemplate template;
        if (transaction.type() == TransactionType.OUTGOING) {
            template = config.getOutgoing();
        } else if (transaction.counterpart() != null && config.getReceivedFromPlayer().enabled()) {
            template = config.getReceivedFromPlayer();
        } else {
            template = config.getIncoming();
        }
        return template.enabled() ? template : null;
    }

    private String render(Player player, NotificationTemplate template, Transaction transaction) {
        String text = template.message()
                .replace("{amount}", config.formatNumber(transaction.amount()))
                .replace("{currency}", config.getCurrencySymbol());

        if (text.contains("{player}")) {
            String name = transaction.counterpart() != null ? transaction.counterpart() : config.getUnknownPlayerName();
            text = text.replace("{player}", name);
        }
        if (text.contains("{balance}")) {
            text = text.replace("{balance}", balanceText(player, transaction));
        }
        if (placeholders != null) {
            text = placeholders.apply(player, text);
        }
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    private String balanceText(Player player, Transaction transaction) {
        BigDecimal balance = transaction.balance() != null ? transaction.balance() : vault.getBalance(player);
        return balance != null ? config.formatNumber(balance) : "?";
    }
}
