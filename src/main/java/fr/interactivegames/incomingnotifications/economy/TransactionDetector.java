package fr.interactivegames.incomingnotifications.economy;

import fr.interactivegames.incomingnotifications.IncomingNotifications;
import fr.interactivegames.incomingnotifications.config.ConfigManager;
import fr.interactivegames.incomingnotifications.notification.NotificationService;
import org.bukkit.entity.Player;

/**
 * Receives transactions from every detection source, filters them and sends the notification.
 * Reports can come from any thread: processing always runs on the main server thread.
 */
public final class TransactionDetector {

    private final IncomingNotifications plugin;
    private final ConfigManager config;
    private final NotificationService notifications;

    public TransactionDetector(IncomingNotifications plugin, ConfigManager config, NotificationService notifications) {
        this.plugin = plugin;
        this.config = config;
        this.notifications = notifications;
    }

    public void report(Transaction transaction) {
        if (!plugin.isEnabled()) {
            return;
        }
        plugin.getServer().getScheduler().runTask(plugin, () -> process(transaction));
    }

    private void process(Transaction transaction) {
        config.debug("Transaction " + transaction.type() + " " + transaction.amount()
                + " from " + transaction.source() + " for " + transaction.playerId()
                + " (counterpart: " + transaction.counterpart() + ")");

        if (!config.isSourceEnabled(transaction.source())) {
            return;
        }
        if (transaction.amount().compareTo(config.getMinimumAmount()) < 0) {
            return;
        }

        Player player = plugin.getServer().getPlayer(transaction.playerId());
        if (player == null) {
            config.debug("Player " + transaction.playerId() + " is offline, no notification sent.");
            return;
        }

        notifications.send(player, transaction);
    }
}
