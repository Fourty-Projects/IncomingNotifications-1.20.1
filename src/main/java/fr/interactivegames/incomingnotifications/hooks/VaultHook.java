package fr.interactivegames.incomingnotifications.hooks;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.OfflinePlayer;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class VaultHook {

    private static final String ESSENTIALS_PACKAGE = "com.earth2me.essentials.";

    private final Economy economy;
    private final Logger logger;
    private boolean balanceErrorReported;

    public VaultHook(Logger logger, Economy economy) {
        this.logger = logger;
        this.economy = economy;
    }

    public String providerName() {
        return economy.getName();
    }

    /**
     * Returns true when the registered Vault economy is EssentialsX itself. In that case, every balance change
     * made through Vault goes through EssentialsX and is reported by its events.
     */
    public boolean isEssentialsProvider() {
        return economy.getClass().getName().startsWith(ESSENTIALS_PACKAGE);
    }

    /**
     * Reads a balance through Vault, rounded to 2 decimals.
     *
     * @return the balance, or null if the provider failed
     */
    public BigDecimal getBalance(OfflinePlayer player) {
        try {
            return BigDecimal.valueOf(economy.getBalance(player)).setScale(2, RoundingMode.HALF_UP);
        } catch (RuntimeException exception) {
            if (!balanceErrorReported) {
                balanceErrorReported = true;
                logger.log(Level.WARNING, "The economy provider failed to return a balance. Further errors will be hidden.", exception);
            }
            return null;
        }
    }
}
