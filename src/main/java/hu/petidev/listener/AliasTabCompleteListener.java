package hu.petidev.listener;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import hu.petidev.alias.AliasRegistry;
import hu.petidev.alias.CommandLine;
import hu.petidev.internal.CommandMapLookup;
import java.util.List;
import java.util.logging.Logger;
import org.bukkit.command.Command;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.TabCompleteEvent;

/**
 * Forwards argument tab-completion for a fully-typed alias label to the real command's own
 * completer.
 *
 * <p>This only forwards argument completions once the alias label is fully typed (e.g.
 * {@code "/gm "}); it does not make the alias label itself appear when tab-completing a partial
 * label such as {@code "/g"}, since that would require registering it as a real Bukkit command.
 */
public class AliasTabCompleteListener implements Listener {

  private final AliasRegistry registry;
  private final Logger logger;

  /**
   * Creates a listener backed by the given alias registry.
   *
   * @param registry the registry to resolve alias triggers against
   * @param logger the logger to report command-map lookup problems to
   */
  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification = "Sharing the plugin's own logger instance is intentional.")
  public AliasTabCompleteListener(AliasRegistry registry, Logger logger) {
    this.registry = registry;
    this.logger = logger;
  }

  /**
   * Replaces the event's completions with the real command's own completions when the buffer
   * starts with a fully-typed alias label.
   *
   * @param event the tab complete event
   */
  @EventHandler
  public void onTabComplete(TabCompleteEvent event) {
    String buffer = event.getBuffer();
    if (!buffer.startsWith("/") || !buffer.contains(" ")) {
      return;
    }
    CommandLine parsed = CommandLine.parse(buffer);
    String real = registry.resolve(parsed.getLabel());
    if (real == null) {
      return;
    }
    Command command = CommandMapLookup.find(real, logger);
    if (command == null) {
      return;
    }
    String[] args = parsed.getArgs().split(" ", -1);
    try {
      List<String> completions = command.tabComplete(event.getSender(), real, args);
      event.setCompletions(completions);
    } catch (RuntimeException e) {
      logger.fine("Real command '" + real + "' failed to provide tab completions: "
          + e.getMessage());
    }
  }
}
