package hu.petidev.listener;

import hu.petidev.alias.AliasRegistry;
import hu.petidev.alias.CommandLine;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

/**
 * Intercepts player-typed commands and redispatches configured aliases to their real command.
 *
 * <p>Permission enforcement for the real command is left entirely to
 * {@link Bukkit#dispatchCommand}; this listener performs no permission checks of its own.
 */
public class PlayerCommandAliasListener implements Listener {

  private final AliasRegistry registry;

  /**
   * Creates a listener backed by the given alias registry.
   *
   * @param registry the registry to resolve alias triggers against
   */
  public PlayerCommandAliasListener(AliasRegistry registry) {
    this.registry = registry;
  }

  /**
   * Cancels and redispatches the event's command when its label matches a configured alias.
   *
   * @param event the player command preprocess event
   */
  @EventHandler(priority = EventPriority.LOWEST)
  public void onPlayerCommand(PlayerCommandPreprocessEvent event) {
    CommandLine parsed = CommandLine.parse(event.getMessage());
    String real = registry.resolve(parsed.getLabel());
    if (real == null) {
      return;
    }
    event.setCancelled(true);
    String args = parsed.getArgs();
    Bukkit.dispatchCommand(event.getPlayer(), args.isEmpty() ? real : real + " " + args);
  }
}
