package hu.petidev.command;

import hu.petidev.alias.AliasRegistry;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

/**
 * Handles {@code /commandalias reload}, re-reading the alias configuration without a restart.
 */
public class ReloadCommand implements CommandExecutor {

  private final AliasRegistry registry;

  /**
   * Creates a reload command backed by the given alias registry.
   *
   * @param registry the registry to reload
   */
  public ReloadCommand(AliasRegistry registry) {
    this.registry = registry;
  }

  @Override
  public boolean onCommand(
      @NotNull CommandSender sender, @NotNull Command command,
      @NotNull String label, @NotNull String[] args) {
    if (args.length != 1 || !args[0].equalsIgnoreCase("reload")) {
      return false;
    }
    int count = registry.reload();
    String message = "Reloaded " + count + " command alias(es).";
    sender.sendMessage(message);
    return true;
  }
}
