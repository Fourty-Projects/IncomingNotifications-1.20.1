# Test procedure

This document describes how to test IncomingNotifications 1.0.0 on a Paper or Spigot 1.20.1 server.

**Status:** not executed yet. The build succeeds (`mvn clean package`), but none of the scenarios below has been run on a live server. Record the result of each scenario when you run it.

## Test environment

- Paper or Spigot 1.20.1, Java 17.
- Vault (latest 1.7.x build).
- EssentialsX 2.20.1 as the economy provider, for scenarios 1 to 3 and 6 to 10.
- Two test accounts: one administrator and one player. Use a second client to see the notifications of the player.
- A Jobs, quests, or vote plugin to test scenarios 3 and 4. Each one is optional and must be chosen by you.
- A second Vault economy plugin for the polling scenario (optional).
- PlaceholderAPI, optional, for scenario 11.

## Preparation

1. Copy `IncomingNotifications-1.0.0.jar` into `plugins/`.
2. Start the server and check the console. Expected message: `Detection: EssentialsX events`.
3. Run `/incomingnotifications info` as an operator. Expected: version `1.0.0`, provider `EssentialsX Economy`, mode `ESSENTIALS_EVENTS`.
4. Set `settings.debug: true` in `config.yml` for the first tests, then reload. Each transaction is logged.

## Scenarios

For each scenario, check: the notification appears in the ActionBar, it shows the exact amount, it is visible only to the recipient, nothing appears in chat, and the console has no error.

### 1. Administrator credits a player with `/eco give`

- **Action:** as an operator, run `/eco give <player> 250`.
- **Expected:** the player sees `+250 $ Vous avez reçu de l'argent !` in the ActionBar. The administrator sees only the normal EssentialsX message.
- **Feasibility:** directly testable with EssentialsX.

### 2. Player receives money with `/pay`

- **Action:** player A runs `/pay <B> 100`.
- **Expected:** B sees `+100 $ Reçu de A`, once. A sees nothing, unless `outgoing` is enabled, in which case A sees `-100 $ ...`.
- **Feasibility:** directly testable with EssentialsX.

### 3. Jobs reward

- **Action:** complete a Jobs action that pays money.
- **Expected:** the player sees one incoming notification with the exact reward.
- **Feasibility:** requires Jobs. Expected to work when EssentialsX is the Vault provider and Jobs deposits through Vault. Confirm with `debug: true`: the log must show `API`.

### 4. Quest reward

- **Action:** complete a quest that gives money.
- **Expected:** one incoming notification.
- **Feasibility:** requires a quest plugin. Same conditions as scenario 3.

### 5. A third-party plugin credits a player through Vault

- **Action:** use a plugin, or an ad-hoc command, that calls `depositPlayer` on the Vault economy.
- **Expected:** one incoming notification, source `API` in debug mode.
- **Feasibility:** directly testable with a test plugin that calls Vault, which is outside this project.

### 6. Several transactions in a short time

- **Action:** run `/eco give <player> 10` five times in one second.
- **Expected in `QUEUE` mode:** five notifications, displayed one after another, none lost, all amounts exact. The queue does not exceed `max-queue-size`.
- **Expected in `REPLACE` mode:** only the last notification remains on screen.
- **Feasibility:** directly testable.

### 7. Outgoing notifications disabled

- **Action:** keep `notifications.outgoing.enabled: false`, then run `/eco take <player> 10` and `/pay <B> 10` as A.
- **Expected:** no outgoing notification for A and no notification for the `/eco take` player.
- **Feasibility:** directly testable.

### 8. Minimum amount applied

- **Action:** set `notifications.minimum-amount: 50`, reload, then run `/eco give <player> 10` and `/eco give <player> 60`.
- **Expected:** only the 60 notification is shown.
- **Feasibility:** directly testable.

### 9. Configuration reload

- **Action:** change `incoming.message` and `incoming.duration`, save, run `/incomingnotifications reload`, then run `/eco give`.
- **Expected:** the new message and duration apply immediately, without restarting the server. A player without `incomingnotifications.reload` gets `no-permission`.
- **Feasibility:** directly testable.

### 10. EssentialsX keeps working

- **Action:** run `/eco`, `/pay`, `/balance`, `/bal` and `/sell` (with an item) with and without the plugin. Compare the results and the messages.
- **Expected:** identical behaviour. No change in balances, no new command, no error in the console.
- **Feasibility:** directly testable.

### 11. Works without PlaceholderAPI

- **Action:** remove PlaceholderAPI, restart, and run `/eco give`. Then run `/incomingnotifications info`.
- **Expected:** notifications work, `PlaceholderAPI: not installed` is shown.
- **Feasibility:** directly testable. With PlaceholderAPI installed, use a message containing `%player_name%` and check it is replaced.

### 12. Clean disable without Vault

- **Action:** remove Vault, restart.
- **Expected:** the console shows Bukkit's missing dependency error for Vault. IncomingNotifications is not enabled and nothing else is affected.
- **Feasibility:** directly testable.

## Additional tests

- **Polling mode:** use a server whose Vault economy provider is not EssentialsX (another Vault economy plugin). Run `/incomingnotifications info`: expected mode `BALANCE_POLLING`. Credit a player through that provider and check that one notification appears within the poll interval. Expected limits: the sender is never named, and the source is `POLLING` in debug mode.
- **Offline player:** credit an offline player with `/eco give`. Expected: no notification and no error. Log in afterwards: no delayed notification.
- **Thread safety:** trigger several Vault calls from an async task in a test plugin. Expected: notifications are sent, no `IllegalStateException` or `Asynchronous` warning in the console.
- **Shutdown:** stop the server while a notification is on screen. Expected: no error in the console.

## Known limits of these tests

- The test environment must match the scenario. Scenarios 3, 4 and 5 depend on the plugins you use.
- A notification visible to a player depends on the client. Check on a standard client with the default HUD.
- Measure polling costs on a server with a realistic number of players before using polling mode in production.
