package hu.petidev.alias;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import hu.petidev.config.AliasConfig;
import java.io.File;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;
import org.bukkit.configuration.file.YamlConfiguration;

/**
 * Holds the live, reloadable mapping from alias trigger to real command name.
 */
public class AliasRegistry {

  private final File aliasesFile;
  private final Logger logger;
  private volatile Map<String, String> aliases;

  /**
   * Creates a registry backed by the given aliases file. The registry is empty until
   * {@link #reload()} is called.
   *
   * @param aliasesFile the aliases.yml file to read from
   * @param logger the logger to report validation problems to
   */
  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification = "Sharing the plugin's own logger instance is intentional.")
  public AliasRegistry(File aliasesFile, Logger logger) {
    this.aliasesFile = aliasesFile;
    this.logger = logger;
    this.aliases = Map.of();
  }

  /**
   * Re-reads the aliases file from disk and atomically replaces the in-memory alias map.
   *
   * @return the number of aliases now active
   */
  public int reload() {
    YamlConfiguration config = YamlConfiguration.loadConfiguration(aliasesFile);
    Map<String, String> parsed = AliasConfig.parse(config, logger);
    this.aliases = parsed;
    return parsed.size();
  }

  /**
   * Looks up the real command for a typed label, case-insensitively.
   *
   * @param label the typed command label
   * @return the real command name, or {@code null} if no alias matches
   */
  public String resolve(String label) {
    return aliases.get(label.toLowerCase(Locale.ROOT));
  }

  /**
   * Returns the number of aliases currently active.
   *
   * @return the active alias count
   */
  public int size() {
    return aliases.size();
  }

  /**
   * Returns a snapshot of the currently active alias triggers.
   *
   * @return the active alias triggers
   */
  public Set<String> triggers() {
    return new LinkedHashSet<>(aliases.keySet());
  }
}
