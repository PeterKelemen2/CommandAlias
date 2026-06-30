package hu.petidev.command;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import hu.petidev.alias.AliasRegistry;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;

class ReloadCommandTest {

  @Test
  void reloadArgInvokesRegistryReloadAndMessagesSender() {
    AliasRegistry registry = Mockito.mock(AliasRegistry.class);
    when(registry.reload()).thenReturn(3);
    ReloadCommand command = new ReloadCommand(registry);
    CommandSender sender = Mockito.mock(CommandSender.class);

    boolean result = command.onCommand(
        sender, Mockito.mock(org.bukkit.command.Command.class), "commandalias",
        new String[] {"reload"});

    assertTrue(result);
    verify(registry).reload();
    verify(sender).sendMessage(ArgumentMatchers.contains("3"));
  }

  @Test
  void reloadArgIsCaseInsensitive() {
    AliasRegistry registry = Mockito.mock(AliasRegistry.class);
    when(registry.reload()).thenReturn(0);
    ReloadCommand command = new ReloadCommand(registry);
    CommandSender sender = Mockito.mock(CommandSender.class);

    boolean result = command.onCommand(
        sender, Mockito.mock(org.bukkit.command.Command.class), "commandalias",
        new String[] {"RELOAD"});

    assertTrue(result);
    verify(registry).reload();
  }

  @Test
  void missingArgReturnsFalseForUsageMessage() {
    AliasRegistry registry = Mockito.mock(AliasRegistry.class);
    ReloadCommand command = new ReloadCommand(registry);
    CommandSender sender = Mockito.mock(CommandSender.class);

    boolean result = command.onCommand(
        sender, Mockito.mock(org.bukkit.command.Command.class), "commandalias", new String[] {});

    assertFalse(result);
    verify(registry, never()).reload();
  }

  @Test
  void unknownSubcommandReturnsFalse() {
    AliasRegistry registry = Mockito.mock(AliasRegistry.class);
    ReloadCommand command = new ReloadCommand(registry);
    CommandSender sender = Mockito.mock(CommandSender.class);

    boolean result = command.onCommand(
        sender, Mockito.mock(org.bukkit.command.Command.class), "commandalias",
        new String[] {"frobnicate"});

    assertFalse(result);
    verify(registry, never()).reload();
  }
}
