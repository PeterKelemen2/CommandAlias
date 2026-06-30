package hu.petidev.config;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Logger;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

/**
 * Parses the {@code aliases} section of a configuration into a validated alias map.
 */
public final class AliasConfig {

  private AliasConfig() {
  }

  /**
   * Parses the {@code aliases} section of the given configuration into a trigger-to-real-command
   * map, logging a warning for every invalid entry that gets skipped.
   *
   * <p>This never throws: a missing section, malformed entries, or duplicate triggers are all
   * logged and skipped rather than failing the whole load.
   *
   * @param config the loaded aliases configuration
   * @param logger the logger to report validation problems to
   * @return a map of lower-cased alias trigger to real command name
   */
  public static Map<String, String> parse(FileConfiguration config, Logger logger) {
    Map<String, String> result = new LinkedHashMap<>();
    ConfigurationSection section = config.getConfigurationSection("aliases");
    if (section == null) {
      return result;
    }
    for (String command : section.getKeys(false)) {
      if (command.isBlank()) {
        logger.warning("Skipping alias entry with a blank command name.");
        continue;
      }
      List<?> rawTriggers = section.getList(command);
      if (rawTriggers == null || rawTriggers.isEmpty()) {
        logger.warning("Command '" + command + "' has no aliases configured; skipping.");
        continue;
      }
      for (Object rawTrigger : rawTriggers) {
        registerTrigger(result, command, rawTrigger, logger);
      }
    }
    return result;
  }

  private static void registerTrigger(
      Map<String, String> result, String command, Object rawTrigger, Logger logger) {
    String trigger = String.valueOf(rawTrigger).trim().toLowerCase(Locale.ROOT);
    if (trigger.isBlank()) {
      logger.warning("Command '" + command + "' has a blank alias trigger; skipping it.");
      return;
    }
    String existing = result.get(trigger);
    if (existing != null) {
      if (!existing.equals(command)) {
        logger.warning("Alias '" + trigger + "' is already mapped to '" + existing
            + "'; ignoring duplicate mapping to '" + command + "'.");
      }
      return;
    }
    result.put(trigger, command);
  }
}
