package fr.interactivegames.incomingnotifications.hooks;

import fr.interactivegames.incomingnotifications.economy.Transaction;
import fr.interactivegames.incomingnotifications.economy.TransactionDetector;
import fr.interactivegames.incomingnotifications.economy.TransactionSource;
import fr.interactivegames.incomingnotifications.economy.TransactionType;
import net.ess3.api.events.UserBalanceUpdateEvent;
import net.essentialsx.api.v2.events.TransactionEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.math.BigDecimal;

/**
 * Observes EssentialsX events only. Never modifies a balance or cancels an event.
 */
public final class EssentialsListener implements Listener {

    private final TransactionDetector detector;

    public EssentialsListener(TransactionDetector detector) {
        this.detector = detector;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onBalanceUpdate(UserBalanceUpdateEvent event) {
        UserBalanceUpdateEvent.Cause cause = event.getCause();
        // /pay is reported with both parties by TransactionEvent, which carries the sender name.
        if (cause == UserBalanceUpdateEvent.Cause.COMMAND_PAY) {
            return;
        }

        Player player = event.getPlayer();
        BigDecimal newBalance = event.getNewBalance();
        BigDecimal delta = newBalance.subtract(event.getOldBalance());
        if (player == null || delta.signum() == 0) {
            return;
        }

        TransactionType type = delta.signum() > 0 ? TransactionType.INCOMING : TransactionType.OUTGOING;
        detector.report(new Transaction(player.getUniqueId(), type, toSource(cause), delta.abs(), newBalance, null));
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onTransaction(TransactionEvent event) {
        BigDecimal amount = event.getAmount();
        var target = event.getTarget();
        if (target == null || amount.signum() <= 0) {
            return;
        }

        Player sender = event.getRequester().getPlayer();
        String senderName = sender != null ? sender.getName() : null;

        if (sender != null) {
            detector.report(new Transaction(sender.getUniqueId(), TransactionType.OUTGOING,
                    TransactionSource.PAY, amount, null, target.getName()));
        }
        detector.report(new Transaction(target.getUUID(), TransactionType.INCOMING,
                TransactionSource.PAY, amount, null, senderName));
    }

    private static TransactionSource toSource(UserBalanceUpdateEvent.Cause cause) {
        return switch (cause) {
            case COMMAND_ECO -> TransactionSource.ECO_COMMAND;
            case COMMAND_PAY -> TransactionSource.PAY;
            case COMMAND_SELL -> TransactionSource.SELL;
            case API -> TransactionSource.API;
            case SPECIAL, UNKNOWN -> TransactionSource.OTHER;
        };
    }
}
