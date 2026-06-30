# CommandAlias

A Paper plugin that lets you define short aliases for any command. Typing the alias runs the
real command with arguments forwarded, exactly as if you'd typed the real command yourself.

## Requirements

- Paper 1.18.2+

## Installation

1. Drop `CommandAlias.jar` into your `plugins/` folder.
2. Restart the server (this generates `plugins/CommandAlias/aliases.yml`).
3. Edit `aliases.yml` to add your own aliases.
4. Run `/commandalias reload` to apply changes without restarting.

## Configuration

`plugins/CommandAlias/aliases.yml`:

```yaml
# Maps a real command (no leading slash) to one or more alias trigger words.
# "/<alias> <args...>" runs "/<real-command> <args...>" with arguments forwarded verbatim.
aliases:
  gamemode:
    - gm
    - gmode
  fly:
    - flying
```

Each top-level key under `aliases` is a real command name; its value is a list of trigger words
that should run it. With the example above, `/gm survival` runs `/gamemode survival`, and
`/gmode creative` runs `/gamemode creative`.

### Behavior

- **Case-insensitive**: `/GM survival` matches the `gm` alias just like `/gm survival`.
- **Arguments are forwarded verbatim**: whatever you type after the alias is appended to the
  real command unchanged.
- **Permissions are inherited from the real command**: CommandAlias does not add its own
  permission nodes for aliases. If a player doesn't have permission to run `/gamemode`, running
  `/gm` gives the same "you do not have permission" response — there's nothing extra to grant.
- **Console aliases work too**: typing `gm survival` (no leading slash) in the server console
  also resolves through the same alias list.
- **Aliases are real, registered commands**: each alias is registered with the server, not just
  intercepted from chat — so it never shows up red in chat as an "unrecognized" command, and
  pressing Tab after it shows the real command's own argument suggestions (e.g. `survival`,
  `creative` after `/gm `).
- **Unknown real commands are not validated at startup**: if an alias points at a command that
  doesn't exist (a typo, or a plugin that hasn't loaded yet), running the alias just shows the
  normal "Unknown command" message when used — it won't block the plugin from starting.
- **`/commandalias reload` updates already-connected players immediately**: it re-registers the
  alias commands and resyncs every online player's command list, so renamed or removed aliases
  stop being recognized without anyone needing to rejoin.

## Commands

| Command                | Description                             | Permission                          |
| ---------------------- | --------------------------------------- | ----------------------------------- |
| `/commandalias reload` | Reloads `aliases.yml` without a restart | `commandalias.reload` (default: op) |

## Building

```text
./gradlew build
```

The JAR is output to `build/libs/`.
