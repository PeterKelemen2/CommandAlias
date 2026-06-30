package hu.petidev.alias;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandMap;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

/**
 * A dynamically registered Bukkit command that forwards execution and tab-completion to the
 * real command its trigger currently resolves to.
 *
 * <p>Registering an actual {@link Command} (rather than only intercepting raw chat input) is
 * what makes clients recognize the alias as a known command instead of showing it in red, and
 * gives it the real command's own tab-completion for free.
 *
 * <p>This command sets no permission of its own; {@link Bukkit#dispatchCommand} enforces the
 * real command's permission when execution is forwarded to it.
 */
public class AliasCommand extends Command {

  private final AliasRegistry registry;
  private final CommandMap commandMap;

  /**
   * Creates an alias command for the given trigger label.
   *
   * @param trigger the alias trigger this command is registered under
   * @param registry the registry to resolve the real command from at execution time
   * @param commandMap the server's command map, used to look up the real command's completer
   */
  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification = "Sharing the server's own command map instance is intentional.")
  public AliasCommand(String trigger, AliasRegistry registry, CommandMap commandMap) {
    super(trigger);
    this.registry = registry;
    this.commandMap = commandMap;
  }

  @Override
  public boolean execute(
      @NotNull CommandSender sender, @NotNull String label, @NotNull String[] args) {
    String real = registry.resolve(getName());
    if (real == null) {
      return false;
    }
    String fullCommand = args.length == 0 ? real : real + " " + String.join(" ", args);
    Bukkit.dispatchCommand(sender, fullCommand);
    return true;
  }

  @Override
  public @NotNull List<String> tabComplete(
      @NotNull CommandSender sender, @NotNull String alias, @NotNull String[] args) {
    String real = registry.resolve(getName());
    Command target = real == null ? null : commandMap.getCommand(real);
    if (target == null) {
      return List.of();
    }
    try {
      return target.tabComplete(sender, real, args);
    } catch (RuntimeException e) {
      return List.of();
    }
  }
}
