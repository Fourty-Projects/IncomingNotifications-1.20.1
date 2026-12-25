package fr.interactivegames.incomingnotifications.config;

/**
 * A configured notification.
 *
 * @param enabled  whether this notification is sent
 * @param type     delivery method
 * @param duration display duration in ticks (ActionBar only)
 * @param message  raw message, before variable replacement and color translation
 */
public record NotificationTemplate(boolean enabled, NotificationType type, long duration, String message) {
}
