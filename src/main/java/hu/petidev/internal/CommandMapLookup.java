package hu.petidev.internal;

import java.lang.reflect.Field;
import java.util.logging.Logger;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandMap;
import org.bukkit.plugin.SimplePluginManager;

/**
 * Reflectively resolves registered {@link Command} instances by name, for tab-completion
 * forwarding only.
 *
 * <p>This is the one piece of reflection in this plugin; alias dispatch itself never needs it
 * since {@link org.bukkit.Bukkit#dispatchCommand} already handles unregistered or vanilla
 * commands correctly on its own. A failure here only degrades tab-completion, logged once.
 */
public final class CommandMapLookup {

  private static volatile CommandMap commandMap;
  private static volatile boolean unavailable;

  private CommandMapLookup() {
  }

  /**
   * Looks up the registered command for the given name.
   *
   * @param name the command name, without a leading slash
   * @param logger the logger to report a one-time reflection failure to
   * @return the registered command, or {@code null} if not found or the command map is
   *     unavailable
   */
  public static Command find(String name, Logger logger) {
    CommandMap map = commandMap(logger);
    return map == null ? null : map.getCommand(name);
  }

  private static CommandMap commandMap(Logger logger) {
    if (unavailable) {
      return null;
    }
    CommandMap map = commandMap;
    if (map != null) {
      return map;
    }
    synchronized (CommandMapLookup.class) {
      if (commandMap != null) {
        return commandMap;
      }
      try {
        Field field = SimplePluginManager.class.getDeclaredField("commandMap");
        field.setAccessible(true);
        commandMap = (CommandMap) field.get(Bukkit.getPluginManager());
        return commandMap;
      } catch (ReflectiveOperationException | ClassCastException e) {
        unavailable = true;
        logger.warning("Could not access the server's command map; "
            + "alias tab-completion forwarding is disabled: " + e.getMessage());
        return null;
      }
    }
  }
}
