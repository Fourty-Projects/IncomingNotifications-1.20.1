package fr.interactivegames.incomingnotifications.economy;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * A balance change observed for one player.
 *
 * @param playerId     the player whose balance changed
 * @param type         whether the balance went up or down
 * @param source       how the change was detected or caused
 * @param amount       absolute amount, always positive
 * @param balance      balance after the change, or null when it must be read from the provider
 * @param counterpart  name of the other party, or null when unknown
 */
public record Transaction(
        UUID playerId,
        TransactionType type,
        TransactionSource source,
        BigDecimal amount,
        BigDecimal balance,
        String counterpart
) {
}
