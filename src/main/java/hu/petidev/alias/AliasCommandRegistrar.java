package hu.petidev.alias;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandMap;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

/**
 * Registers each configured alias as a real {@link Command} so that clients recognize it (no
 * red chat text) and tab-complete its arguments using the real command's own completer.
 */
public class AliasCommandRegistrar {

  private final Plugin plugin;
  private final AliasRegistry registry;
  private final CommandMap commandMap;
  private final List<Command> registered = new ArrayList<>();

  /**
   * Creates a registrar for the given plugin and alias registry.
   *
   * @param plugin the owning plugin, used as the registration fallback prefix
   * @param registry the registry to read the current alias set from
   * @param commandMap the server's command map to register and unregister against
   */
  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification = "Sharing the owning plugin and the server's command map is intentional.")
  public AliasCommandRegistrar(Plugin plugin, AliasRegistry registry, CommandMap commandMap) {
    this.plugin = plugin;
    this.registry = registry;
    this.commandMap = commandMap;
  }

  /**
   * Re-reads the alias configuration, re-registers the current set of alias commands, and
   * resyncs already-connected players so they immediately see the updated command list.
   *
   * @return the number of aliases now active
   */
  public int reload() {
    // Command#unregister only resets the command's own bookkeeping; the server still dispatches
    // to it until its entry is also removed from the live getKnownCommands() map.
    commandMap.getKnownCommands().values().removeAll(registered);
    registered.forEach(command -> command.unregister(commandMap));
    registered.clear();

    int count = registry.reload();

    String fallbackPrefix = plugin.getName().toLowerCase(Locale.ROOT);
    for (String trigger : registry.triggers()) {
      AliasCommand command = new AliasCommand(trigger, registry, commandMap);
      commandMap.register(fallbackPrefix, command);
      registered.add(command);
    }

    Bukkit.getOnlinePlayers().forEach(Player::updateCommands);
    return count;
  }
}
