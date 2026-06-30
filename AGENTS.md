This repository is a Paper/Bukkit Minecraft plugin called **CommandAlias**. It lets server
operators define command aliases in a config file (e.g. `/gamemode` ↔ `gm`, `gmode`); typing the
alias forwards to the real command with arguments preserved.

## Architecture

**Entry point**: `hu.petidev.CommandAlias extends JavaPlugin`. In `plugin.yml`,
`${PACKAGE}.${NAME}` identifies the main class; the `processResources` task fills these
placeholders at build time from `group` in `build.gradle.kts` and `rootProject.name` in
`settings.gradle.kts`. The main class name must always match `rootProject.name` exactly.

**Aliases are real, dynamically registered commands, not event interception.** An earlier
version of this plugin intercepted raw chat input via `PlayerCommandPreprocessEvent` /
`ServerCommandEvent` and cancelled+redispatched it. That worked functionally, but Minecraft
clients only stop showing a typed command in red once the server's *known command list*
includes it — interception alone never added anything to that list. Paper's API (unlike vanilla
Bukkit) publicly exposes `Server#getCommandMap()`, so this plugin instead registers a real
`org.bukkit.command.Command` per alias trigger — no reflection required, and tab-completion and
console support come for free from the normal command-dispatch pipeline instead of needing
separate workarounds.

**`hu.petidev.alias.AliasCommand`** is the registered `Command` implementation. It is
constructed with a trigger label, the `AliasRegistry`, and the server's `CommandMap`.
`execute()` resolves the real command via the registry and forwards via
`Bukkit.dispatchCommand`, joining `args` back into a string; `tabComplete()` looks up the real
command's own registered `Command` via the command map and delegates to its completer. It sets
no permission of its own — `Bukkit.dispatchCommand` enforces the real command's permission when
forwarding, so CommandAlias never needs its own permission nodes for aliases.

**`hu.petidev.alias.AliasCommandRegistrar`** owns the registration lifecycle: `reload()`
unregisters the previously-registered `AliasCommand` instances, re-reads the alias config via
`AliasRegistry.reload()`, registers a fresh `AliasCommand` per active trigger, and calls
`Player#updateCommands()` for every online player so already-connected clients see the updated
command list immediately (new joins always see the current list since registration happens
during `onEnable()`, before any player connects).

Unregistering is subtler than it looks: `Command#unregister(CommandMap)` only resets the
command's own `isRegistered()` bookkeeping — verified against `SimpleCommandMap`'s actual
bytecode, it does **not** remove the entry from `CommandMap#getKnownCommands()`, which is the
live map the server dispatches against. `AliasCommandRegistrar` also removes by value from that
map directly; skipping this step would leave renamed or deleted aliases dispatchable forever
after a `/commandalias reload`.

**`hu.petidev.alias.AliasRegistry`** holds the live trigger-to-real-command map, backed by
`plugins/CommandAlias/aliases.yml`, plus `triggers()` (the current active trigger set, used by
the registrar to know what to register). `hu.petidev.config.AliasConfig` is the pure
parser/validator (no Bukkit state) that builds the map from a `FileConfiguration`; invalid
entries (blank keys, duplicate triggers across different commands, etc.) are logged and skipped
rather than failing the whole load.

**Reload command**: `/commandalias reload` is declared under `commands:`/`permissions:` in
`plugin.yml` and handled by `hu.petidev.command.ReloadCommand`, which delegates to
`AliasCommandRegistrar.reload()`. The `permission:` field on the `commands:` entry means Bukkit
enforces it before `onCommand` runs — no redundant permission check inside the handler.

**JAR packaging**: the standard `jar` task is disabled; `shadowJar` is the sole output
(`archiveClassifier` `""`). `assemble` depends on `shadowJar`.

**Versioning logic** (in `build.gradle.kts`):

- No `-Pver` supplied -> `yyMMdd-HHmm-SNAPSHOT`
- `-Pver=vX.Y.Z-RC-N` -> `X.Y.Z-RC-N-SNAPSHOT`
- `-Pver=vX.Y.Z` -> `X.Y.Z` (stable release)

**CI workflows** (`.github/workflows/`):

- `ci.yml`: builds and tests on Ubuntu for pushes and PRs against `main`.
- `tag.yml`: on a `v*` tag push, builds with `-Pver` set to the tag and creates a draft GitHub
  release attaching `build/libs/CommandAlias*.jar`.

## Testing conventions

JUnit 5 + Mockito 5. Pure parsing/validation logic (`AliasConfig`) is tested without mocks,
using real `YamlConfiguration` instances. File-backed classes (`AliasRegistry`) are tested
against a real `@TempDir`. `AliasCommand` and `AliasCommandRegistrar` are tested with mocked
`AliasRegistry`/`CommandMap`/`Plugin`, static-mocking `org.bukkit.Bukkit` where code calls
`Bukkit.dispatchCommand`/`Bukkit.getOnlinePlayers`. The registrar's unregister-correctness test
wires a real backing `Map` into a mocked `CommandMap#getKnownCommands()` (with a `doAnswer` that
simulates `register()` actually inserting into it) specifically to catch the
`getKnownCommands()`-removal regression described above.

Checkstyle (Google style, `maxWarnings = 0`) requires a Javadoc comment on every public class and
method; SpotBugs runs as part of `build` as well.
