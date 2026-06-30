package hu.petidev.command;

import hu.petidev.alias.AliasCommandRegistrar;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

/**
 * Handles {@code /commandalias reload}, re-reading the alias configuration without a restart.
 */
public class ReloadCommand implements CommandExecutor {

  private final AliasCommandRegistrar registrar;

  /**
   * Creates a reload command backed by the given alias command registrar.
   *
   * @param registrar the registrar to reload
   */
  public ReloadCommand(AliasCommandRegistrar registrar) {
    this.registrar = registrar;
  }

  @Override
  public boolean onCommand(
      @NotNull CommandSender sender, @NotNull Command command,
      @NotNull String label, @NotNull String[] args) {
    if (args.length != 1 || !args[0].equalsIgnoreCase("reload")) {
      return false;
    }
    int count = registrar.reload();
    String message = "Reloaded " + count + " command alias(es).";
    sender.sendMessage(message);
    return true;
  }
}
