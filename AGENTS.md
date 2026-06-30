This repository is a Paper/Bukkit Minecraft plugin called **CommandAlias**. It lets server
operators define command aliases in a config file (e.g. `/gamemode` ↔ `gm`, `gmode`); typing the
alias forwards to the real command with arguments preserved.

## Architecture

**Entry point**: `hu.petidev.CommandAlias extends JavaPlugin`. In `plugin.yml`,
`${PACKAGE}.${NAME}` identifies the main class; the `processResources` task fills these
placeholders at build time from `group` in `build.gradle.kts` and `rootProject.name` in
`settings.gradle.kts`. The main class name must always match `rootProject.name` exactly.

**Alias interception is event-based, not command registration**: `onEnable()` registers
`hu.petidev.listener.PlayerCommandAliasListener` (`PlayerCommandPreprocessEvent`) and
`hu.petidev.listener.ServerCommandAliasListener` (`ServerCommandEvent`), both at
`EventPriority.LOWEST` so the translation happens before any other plugin reacts to the raw
alias text. On a match, the listener cancels the event and calls `Bukkit.dispatchCommand(...)`
with the real command and forwarded arguments — this re-enters the normal command pipeline as a
fresh command, so permission enforcement for the real command applies exactly as if it had been
typed directly. CommandAlias defines no permission nodes for aliases themselves.

**`hu.petidev.alias.AliasRegistry`** holds the live trigger-to-real-command map, backed by
`plugins/CommandAlias/aliases.yml`. `reload()` re-reads the file and atomically swaps the map —
this is what `/commandalias reload` calls, so config changes never require a restart.
`hu.petidev.config.AliasConfig` is the pure parser/validator (no Bukkit state) that builds the
map from a `FileConfiguration`; invalid entries (blank keys, duplicate triggers across different
commands, etc.) are logged and skipped rather than failing the whole load.

`hu.petidev.alias.CommandLine` is the shared label/argument-splitting helper used by all three
listeners (the two dispatch listeners plus the tab-completion listener below) — it strips a
leading slash, normalizes only the label/argument boundary, and preserves trailing/internal
whitespace in the argument tail (needed for correct tab-completion).

**Tab-completion forwarding**: `hu.petidev.listener.AliasTabCompleteListener` listens on
`TabCompleteEvent` and forwards argument completions to the real command's own completer once an
alias label is fully typed. This requires looking up the real command's registered `Command`
object, which Bukkit doesn't expose publicly — `hu.petidev.internal.CommandMapLookup` is the one
piece of reflection in this plugin (reading `SimplePluginManager`'s private `commandMap` field),
isolated specifically so a future API change degrades only tab-completion, not alias dispatch.

**Reload command**: `/commandalias reload` is declared under `commands:`/`permissions:` in
`plugin.yml` and handled by `hu.petidev.command.ReloadCommand`. The `permission:` field on the
`commands:` entry means Bukkit enforces it before `onCommand` runs — no redundant permission
check inside the handler.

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

JUnit 5 + Mockito 5 (static mocking of `org.bukkit.Bukkit` is used where listeners call
`Bukkit.dispatchCommand`). Pure parsing/validation logic (`AliasConfig`, `CommandLine`) is tested
without mocks, using real `YamlConfiguration` instances. File-backed classes (`AliasRegistry`)
are tested against a real `@TempDir`. Constructing real Bukkit event objects (rather than mocking
the event itself) in tests requires stubbing whatever the event's constructor touches internally
(e.g. `Player#getServer()` for `PlayerCommandPreprocessEvent`, or wrapping construction inside a
`Bukkit` static mock for `ServerCommandEvent`) — see the existing listener tests for the pattern.

Checkstyle (Google style, `maxWarnings = 0`) requires a Javadoc comment on every public class and
method; SpotBugs runs as part of `build` as well.
