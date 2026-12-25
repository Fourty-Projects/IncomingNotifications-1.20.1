package fr.interactivegames.incomingnotifications.economy;

import fr.interactivegames.incomingnotifications.IncomingNotifications;
import fr.interactivegames.incomingnotifications.hooks.VaultHook;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Fallback detection for economy providers that do not expose events. Compares the balance of each online
 * player with the previous reading. Only reads balances, never writes them.
 */
final class BalancePoller implements Runnable {

    private final IncomingNotifications plugin;
    private final VaultHook vault;
    private final TransactionDetector detector;
    private final Map<UUID, BigDecimal> lastBalances = new HashMap<>();
    private BukkitTask task;

    BalancePoller(IncomingNotifications plugin, VaultHook vault, TransactionDetector detector) {
        this.plugin = plugin;
        this.vault = vault;
        this.detector = detector;
    }

    void start(long intervalTicks) {
        task = plugin.getServer().getScheduler().runTaskTimer(plugin, this, intervalTicks, intervalTicks);
    }

    void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
        lastBalances.clear();
    }

    @Override
    public void run() {
        lastBalances.keySet().removeIf(id -> plugin.getServer().getPlayer(id) == null);

        for (Player player : plugin.getServer().getOnlinePlayers()) {
            BigDecimal balance = vault.getBalance(player);
            if (balance == null) {
                continue;
            }

            BigDecimal previous = lastBalances.put(player.getUniqueId(), balance);
            if (previous == null) {
                continue;
            }

            BigDecimal delta = balance.subtract(previous);
            if (delta.signum() == 0) {
                continue;
            }

            TransactionType type = delta.signum() > 0 ? TransactionType.INCOMING : TransactionType.OUTGOING;
            detector.report(new Transaction(player.getUniqueId(), type, TransactionSource.POLLING,
                    delta.abs(), balance, null));
        }
    }
}
