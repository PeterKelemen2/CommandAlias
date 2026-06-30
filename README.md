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
- **Tab-completion is forwarded for arguments only**: once you've fully typed an alias label
  (e.g. `/gm `), pressing Tab shows the real command's own suggestions (e.g. `survival`,
  `creative`). Tab-completing a partial alias label itself (e.g. `/g`) won't suggest `gm`,
  since that would require registering it as a real server command.
- **Unknown real commands are not validated at startup**: if an alias points at a command that
  doesn't exist (a typo, or a plugin that hasn't loaded yet), running the alias just shows the
  normal "Unknown command" message when used — it won't block the plugin from starting.

## Commands

| Command               | Description                                  | Permission           |
|------------------------|-----------------------------------------------|-----------------------|
| `/commandalias reload` | Reloads `aliases.yml` without a restart       | `commandalias.reload` (default: op) |

## Building

```text
./gradlew build
```

The JAR is output to `build/libs/`.
