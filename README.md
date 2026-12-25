# IncomingNotifications

**Configurable ActionBar notifications for incoming and outgoing economy transactions.**

IncomingNotifications shows a short message above the hotbar when a player receives money, for example:

```
+250 $ Vous avez reçu de l'argent !
```

It is a complementary plugin. It observes transactions and sends notifications. It never replaces your economy plugin, never creates an economy, and never changes a balance.

> **Status:** version 1.0.0 is compiled against the Spigot API 1.20.1 and against the EssentialsX 2.20.1 API. Runtime behaviour on a live server has not been verified yet. See [docs/TESTING.md](docs/TESTING.md) for the test procedure.

---

## Features

- ActionBar notifications for incoming money, with the exact transaction amount.
- Optional notifications for outgoing money (disabled by default).
- Special message for `/pay`, showing the sender's name.
- Fully customizable messages with color codes and variables.
- Configurable display duration, in ticks.
- Queue or replace mode for several transactions in a short time.
- Minimum amount filter.
- Choice of sources to notify (`/eco`, `/pay`, `/sell`, Vault/API, other).
- Optional PlaceholderAPI support in messages.
- Works with any Vault economy provider. Best detection with EssentialsX as the provider.
- Configuration reload without restarting the server.
- No message in chat by default. No permanent ActionBar.

## Screenshots

![Incoming ActionBar notification](https://raw.githubusercontent.com/Fourty-Projects/IncomingNotifications-1.20.1/main/docs/images/actionbar-incoming.png)

![Incoming notification from a player (/pay)](https://raw.githubusercontent.com/Fourty-Projects/IncomingNotifications-1.20.1/main/docs/images/actionbar-pay.png)

![Outgoing ActionBar notification](https://raw.githubusercontent.com/Fourty-Projects/IncomingNotifications-1.20.1/main/docs/images/actionbar-outgoing.png)

<!-- TODO: add docs/images/config.png (screenshot of config.yml, notifications section). -->


---

## Compatibility

| Item | Version |
| --- | --- |
| Minecraft | 1.20.1 (primary target) |
| Java | 17 |
| Server software | Spigot and Paper, using the Spigot API |
| Economy | Vault-compatible provider (EssentialsX 2.20.1 recommended) |

The plugin only uses the Spigot API, so it should run on Paper. Paper-only APIs are not used.

## Dependencies

| Plugin | Required | Purpose |
| --- | --- | --- |
| [Vault](https://www.spigotmc.org/resources/vault.34315/) ([VaultUnlocked on Modrinth](https://modrinth.com/plugin/vaultunlocked), untested) | **Yes** | Economy interface and balance reading |
| An economy provider (for example [EssentialsX](https://modrinth.com/plugin/essentialsx) 2.20.1) | **Yes** | Stores balances. Without a provider, the plugin disables itself |
| [PlaceholderAPI](https://modrinth.com/plugin/placeholderapi) | No | Placeholders in messages |

Without EssentialsX as the provider, detection uses balance polling. See [How detection works](#how-detection-works).

---

## Installation

1. Install Vault and an economy provider, for example EssentialsX.
2. Optionally install PlaceholderAPI.
3. Download `IncomingNotifications-1.0.0.jar` from the release page, or build it yourself (see [Building from source](#building-from-source)).
4. Put the JAR in your server's `plugins/` folder.
5. Start the server. The file `plugins/IncomingNotifications/config.yml` is created.
6. Adjust the configuration, then run `/incomingnotifications reload`.

---

## Configuration

The configuration file is `plugins/IncomingNotifications/config.yml`. Every option is documented in the file itself. The main sections are:

| Section | Purpose |
| --- | --- |
| `settings` | Debug mode, currency symbol, unknown player name, locale, number format |
| `notifications.minimum-amount` | Ignore transactions below this amount |
| `notifications.incoming` | Notification for received money |
| `notifications.outgoing` | Notification for sent or deducted money (disabled by default) |
| `notifications.received-from-player` | Notification used for `/pay`, when the sender is known |
| `notifications.sources` | Enable or disable each source (`eco-command`, `pay`, `sell`, `api`, `other`) |
| `display` | `stacking-mode` (`QUEUE` or `REPLACE`), `max-queue-size`, `queue-display-ticks` |
| `detection` | `fallback-polling` and `poll-interval-ticks` |
| `messages` | Prefix and command messages |

Each notification has these keys:

| Key | Type | Description |
| --- | --- | --- |
| `enabled` | boolean | Enables or disables this notification |
| `type` | `ACTIONBAR` or `CHAT` | Delivery method |
| `duration` | integer | Display time in ticks (20 ticks = 1 second). Ignored for `CHAT` |
| `message` | text | The message. Supports `&` color codes and variables |

### Example: default incoming notification

```yaml
notifications:
  incoming:
    enabled: true
    type: ACTIONBAR
    duration: 60
    message: "&a+{amount} {currency} &7Vous avez reçu de l'argent !"
```

### Example: English messages with an outgoing notification

```yaml
settings:
  currency-symbol: "$"
  number-format: "#,##0.##"

notifications:
  incoming:
    enabled: true
    message: "&a+{amount} {currency} &7You received money!"
  outgoing:
    enabled: true
    message: "&c-{amount} {currency} &7You sent money!"
  received-from-player:
    enabled: true
    message: "&a+{amount} {currency} &7Received from &f{player}"
```

### Example: replace mode

```yaml
display:
  stacking-mode: REPLACE
```

### Example: ignore small amounts and /eco commands

```yaml
notifications:
  minimum-amount: 1.0
  sources:
    eco-command: false
```

### Color codes

Messages use legacy Minecraft color codes with `&`: `&a` green, `&c` red, `&e` yellow, `&7` gray, `&f` white, `&l` bold, `&r` reset.

---

## Commands

| Command | Description | Permission |
| --- | --- | --- |
| `/incomingnotifications reload` | Reloads `config.yml` | `incomingnotifications.reload` |
| `/incomingnotifications info` | Shows version, economy provider, detection mode | `incomingnotifications.admin` |

Alias: `/inotifications`.

The plugin adds no economy command.

## Permissions

| Permission | Default | Description |
| --- | --- | --- |
| `incomingnotifications.admin` | op | Access to administrative commands (`info`) |
| `incomingnotifications.reload` | op | Reload the configuration |

Notifications are sent to every player who receives or sends money. No permission is needed to receive them.

## Placeholders

### Variables of IncomingNotifications

| Variable | Description |
| --- | --- |
| `{amount}` | Absolute amount of the transaction, formatted with `settings.number-format` |
| `{balance}` | Balance of the notified player after the transaction |
| `{player}` | Name of the other party. Uses `settings.unknown-player-name` when unknown |
| `{currency}` | Currency symbol from `settings.currency-symbol` |

The position of the symbol is chosen by your message. Write `{amount} {currency}` for `250 $`, or `{currency}{amount}` for `$250`.

### PlaceholderAPI

When PlaceholderAPI is installed, any placeholder can be used in a message, for example `%vault_eco_balance%`. Those placeholders are resolved for the notified player. If PlaceholderAPI is missing, the plugin works normally and these placeholders are simply not replaced.

The plugin does not register its own PlaceholderAPI expansion in version 1.0.0.

---

## How detection works

Vault has no event for transactions. Vault only offers methods that read or change balances. Detection therefore depends on the economy provider.

### With EssentialsX as the Vault provider (recommended)

IncomingNotifications listens to two EssentialsX events, without changing anything:

- **`UserBalanceUpdateEvent`** (`net.ess3.api.events`, EssentialsX 2.20.1): fired before every balance change. It carries the player, the old balance, the new balance and a `Cause`. The plugin computes the difference and notifies the player.
- **`TransactionEvent`** (`net.essentialsx.api.v2.events`, EssentialsX 2.20.1): fired after each successful `/pay`. It carries the sender, the receiver and the amount. It is used to name the other party.

| Source | How it is detected | Sender known |
| --- | --- | --- |
| `/eco give` (and `take`, `set`, `reset`) | `UserBalanceUpdateEvent`, cause `COMMAND_ECO` | No |
| `/pay` | `TransactionEvent`, both parties. The `COMMAND_PAY` balance events are skipped to avoid duplicates | Yes |
| `/sell` | `UserBalanceUpdateEvent`, cause `COMMAND_SELL` | No |
| Plugins using Vault (Jobs, quests, votes, events, shops) | `UserBalanceUpdateEvent`, cause `API`, because EssentialsX's Vault provider calls `setMoney` with this cause | No |
| Other internal EssentialsX changes | `UserBalanceUpdateEvent`, cause `UNKNOWN` or `SPECIAL` | No |

Because all of this goes through EssentialsX, every Vault call handled by EssentialsX is covered.

### With another Vault provider

EssentialsX events are not available. The plugin then compares the balance of each online player with the previous reading, every `detection.poll-interval-ticks` ticks (2 seconds by default). This mode:

- detects that a balance changed, but not why,
- cannot name the sender of a `/pay`,
- merges all changes that happen within one interval (a gain and a loss in the same interval cancel each other out),
- reports every balance change, including those made by an administrator.

Polling reads balances only. It never writes them.

## Behaviour with several transactions

- **`QUEUE` (default):** notifications appear one after another. Each one is shown for at most `display.queue-display-ticks` while others wait. The queue holds up to `display.max-queue-size` notifications, and the oldest waiting one is dropped first.
- **`REPLACE`:** each new notification replaces the current one immediately.

An ActionBar is only sent while a notification is active. The plugin does not clear the ActionBar when a notification ends, so an ActionBar from another plugin is not overwritten at other times. When two plugins send ActionBars at the same moment, the last one sent is displayed.

---

## Limitations

- **Not tested on a live server yet.** The code compiles, but in-game behaviour, including detection of Jobs, quests and votes, must be checked with [docs/TESTING.md](docs/TESTING.md).
- **Sender identification is only available for `/pay`.** Other sources do not tell which plugin caused the change, so the message is generic.
- **Polling mode is approximate**, as described above.
- **Offline players do not receive notifications.** Nothing is stored for later.
- **Admin changes are reported as transactions.** `/eco set` uses the same cause as `/eco give`, so it appears as an incoming or outgoing notification depending on the difference. Disable `sources.eco-command` if this is not wanted.
- **Purchases can appear as outgoing transactions.** Shops that withdraw money through Vault produce outgoing notifications. Outgoing notifications are disabled by default.
- **Balances changed without the economy API are not detected.** Direct edits of EssentialsX user data files, or database changes, produce no event.
- **Only legacy color codes (`&`) are supported**, not hex colors.
- **The plugin does not detect whether another plugin is showing an ActionBar.** It cannot prevent overlap.

---

## Building from source

Requirements: JDK 17 and Maven 3.8 or newer. The build needs access to the Maven repositories listed in `pom.xml`.

```bash
mvn clean package
```

The plugin is produced in `target/IncomingNotifications-1.0.0.jar`. Copy it to your server's `plugins/` folder.

The dependencies (Spigot API, Vault, EssentialsX, PlaceholderAPI) are `provided`, so the JAR contains only the plugin's own classes and resources.

---

## Contributing

Contributions are welcome.

1. Open an issue first for significant changes, so the approach can be discussed.
2. Fork the repository and create a branch.
3. Keep changes consistent with the existing code: Java 17, no new runtime dependencies without a good reason, and no code specific to one server.
4. Make sure `mvn clean package` succeeds.
5. Describe the test you ran in the pull request. For detection changes, state which economy provider and which source you tested.

---

## License

Released under the [MIT License](LICENSE). Copyright (c) 2026 Interactive Games.
