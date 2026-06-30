package hu.petidev.command;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import hu.petidev.alias.AliasCommandRegistrar;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;

class ReloadCommandTest {

  @Test
  void reloadArgInvokesRegistrarReloadAndMessagesSender() {
    AliasCommandRegistrar registrar = Mockito.mock(AliasCommandRegistrar.class);
    when(registrar.reload()).thenReturn(3);
    ReloadCommand command = new ReloadCommand(registrar);
    CommandSender sender = Mockito.mock(CommandSender.class);

    boolean result = command.onCommand(
        sender, Mockito.mock(org.bukkit.command.Command.class), "commandalias",
        new String[] {"reload"});

    assertTrue(result);
    verify(registrar).reload();
    verify(sender).sendMessage(ArgumentMatchers.contains("3"));
  }

  @Test
  void reloadArgIsCaseInsensitive() {
    AliasCommandRegistrar registrar = Mockito.mock(AliasCommandRegistrar.class);
    when(registrar.reload()).thenReturn(0);
    ReloadCommand command = new ReloadCommand(registrar);
    CommandSender sender = Mockito.mock(CommandSender.class);

    boolean result = command.onCommand(
        sender, Mockito.mock(org.bukkit.command.Command.class), "commandalias",
        new String[] {"RELOAD"});

    assertTrue(result);
    verify(registrar).reload();
  }

  @Test
  void missingArgReturnsFalseForUsageMessage() {
    AliasCommandRegistrar registrar = Mockito.mock(AliasCommandRegistrar.class);
    ReloadCommand command = new ReloadCommand(registrar);
    CommandSender sender = Mockito.mock(CommandSender.class);

    boolean result = command.onCommand(
        sender, Mockito.mock(org.bukkit.command.Command.class), "commandalias", new String[] {});

    assertFalse(result);
    verify(registrar, never()).reload();
  }

  @Test
  void unknownSubcommandReturnsFalse() {
    AliasCommandRegistrar registrar = Mockito.mock(AliasCommandRegistrar.class);
    ReloadCommand command = new ReloadCommand(registrar);
    CommandSender sender = Mockito.mock(CommandSender.class);

    boolean result = command.onCommand(
        sender, Mockito.mock(org.bukkit.command.Command.class), "commandalias",
        new String[] {"frobnicate"});

    assertFalse(result);
    verify(registrar, never()).reload();
  }
}
