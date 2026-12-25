package fr.interactivegames.incomingnotifications.economy;

public enum DetectionMode {
    /** EssentialsX balance and transaction events. Covers Vault calls when EssentialsX is the provider. */
    ESSENTIALS_EVENTS,
    /** Periodic balance comparison through Vault. Used for other economy providers. */
    BALANCE_POLLING,
    /** No detection is active. */
    DISABLED
}
