package hu.petidev.listener;

import com.destroystokyo.paper.event.server.AsyncTabCompleteEvent;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import hu.petidev.alias.AliasRegistry;
import hu.petidev.alias.CommandLine;
import java.util.List;
import org.bukkit.command.Command;
import org.bukkit.command.CommandMap;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

/**
 * Forwards argument tab-completion for a fully-typed alias label to the real command's own
 * completer.
 *
 * <p>This listens on Paper's {@link AsyncTabCompleteEvent} rather than overriding
 * {@code Command#tabComplete} directly: that event fires before the vanilla/Brigadier
 * suggestion pipeline runs for a dynamically registered command, and {@link
 * AsyncTabCompleteEvent#setHandled} lets us fully replace the result instead of risking falling
 * through to the default "suggest matching online player names" behavior.
 */
public class AliasTabCompleteListener implements Listener {

  private final AliasRegistry registry;
  private final CommandMap commandMap;

  /**
   * Creates a listener backed by the given alias registry and command map.
   *
   * @param registry the registry to resolve alias triggers against
   * @param commandMap the server's command map, used to look up the real command's completer
   */
  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification = "Sharing the server's own command map instance is intentional.")
  public AliasTabCompleteListener(AliasRegistry registry, CommandMap commandMap) {
    this.registry = registry;
    this.commandMap = commandMap;
  }

  /**
   * Replaces the event's completions with the real command's own completions when the buffer
   * starts with a fully-typed alias label.
   *
   * @param event the async tab complete event
   */
  @EventHandler
  public void onAsyncTabComplete(AsyncTabCompleteEvent event) {
    if (!event.isCommand()) {
      return;
    }
    String buffer = event.getBuffer();
    if (!buffer.startsWith("/") || !buffer.contains(" ")) {
      return;
    }
    CommandLine parsed = CommandLine.parse(buffer);
    String real = registry.resolve(parsed.getLabel());
    if (real == null) {
      return;
    }
    Command target = commandMap.getCommand(real);
    if (target == null) {
      return;
    }
    String[] args = parsed.getArgs().split(" ", -1);
    try {
      List<String> completions = target.tabComplete(event.getSender(), real, args);
      event.setCompletions(completions);
      event.setHandled(true);
    } catch (RuntimeException e) {
      // Leave the event unhandled so the default completion behavior still applies.
    }
  }
}
