package fr.interactivegames.incomingnotifications.economy;

public enum TransactionSource {
    /** /eco give, take, set or reset (EssentialsX). */
    ECO_COMMAND,
    /** /pay (EssentialsX). */
    PAY,
    /** /sell (EssentialsX). */
    SELL,
    /** Vault or plugins calling the EssentialsX economy API. */
    API,
    /** Other EssentialsX balance changes without a known cause. */
    OTHER,
    /** Balance difference found by the fallback balance poller. */
    POLLING
}
