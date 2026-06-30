package hu.petidev.alias;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandMap;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

class AliasCommandTest {

  @Test
  void executeDispatchesRealCommandWithForwardedArgs() {
    AliasRegistry registry = Mockito.mock(AliasRegistry.class);
    when(registry.resolve("gm")).thenReturn("gamemode");
    AliasCommand command =
        new AliasCommand("gm", registry, Mockito.mock(CommandMap.class));
    CommandSender sender = Mockito.mock(CommandSender.class);

    try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
      boolean result = command.execute(sender, "gm", new String[] {"survival"});
      assertTrue(result);
      bukkit.verify(() -> Bukkit.dispatchCommand(sender, "gamemode survival"));
    }
  }

  @Test
  void executeWithNoArgsDispatchesBareCommand() {
    AliasRegistry registry = Mockito.mock(AliasRegistry.class);
    when(registry.resolve("gm")).thenReturn("gamemode");
    AliasCommand command =
        new AliasCommand("gm", registry, Mockito.mock(CommandMap.class));
    CommandSender sender = Mockito.mock(CommandSender.class);

    try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
      command.execute(sender, "gm", new String[] {});
      bukkit.verify(() -> Bukkit.dispatchCommand(sender, "gamemode"));
    }
  }

  @Test
  void executeReturnsFalseWhenTriggerNoLongerResolves() {
    AliasRegistry registry = Mockito.mock(AliasRegistry.class);
    when(registry.resolve("gm")).thenReturn(null);
    AliasCommand command =
        new AliasCommand("gm", registry, Mockito.mock(CommandMap.class));
    CommandSender sender = Mockito.mock(CommandSender.class);

    boolean result = command.execute(sender, "gm", new String[] {"survival"});

    assertFalse(result);
  }

  @Test
  void tabCompleteDelegatesToRealCommand() {
    AliasRegistry registry = Mockito.mock(AliasRegistry.class);
    when(registry.resolve("gm")).thenReturn("gamemode");
    CommandMap commandMap = Mockito.mock(CommandMap.class);
    Command real = Mockito.mock(Command.class);
    when(commandMap.getCommand("gamemode")).thenReturn(real);
    CommandSender sender = Mockito.mock(CommandSender.class);
    List<String> expected = List.of("survival", "creative");
    when(real.tabComplete(sender, "gamemode", new String[] {"s"})).thenReturn(expected);
    AliasCommand command = new AliasCommand("gm", registry, commandMap);

    List<String> result = command.tabComplete(sender, "gm", new String[] {"s"});

    assertEquals(expected, result);
  }

  @Test
  void tabCompleteReturnsEmptyWhenRealCommandNotFound() {
    AliasRegistry registry = Mockito.mock(AliasRegistry.class);
    when(registry.resolve("gm")).thenReturn("gamemode");
    CommandMap commandMap = Mockito.mock(CommandMap.class);
    when(commandMap.getCommand("gamemode")).thenReturn(null);
    AliasCommand command = new AliasCommand("gm", registry, commandMap);
    CommandSender sender = Mockito.mock(CommandSender.class);

    List<String> result = command.tabComplete(sender, "gm", new String[] {"s"});

    assertTrue(result.isEmpty());
  }

  @Test
  void tabCompleteReturnsEmptyWhenRealCommandThrows() {
    AliasRegistry registry = Mockito.mock(AliasRegistry.class);
    when(registry.resolve("gm")).thenReturn("gamemode");
    CommandMap commandMap = Mockito.mock(CommandMap.class);
    Command real = Mockito.mock(Command.class);
    when(commandMap.getCommand("gamemode")).thenReturn(real);
    CommandSender sender = Mockito.mock(CommandSender.class);
    when(real.tabComplete(sender, "gamemode", new String[] {"s"}))
        .thenThrow(new IllegalArgumentException("bad"));
    AliasCommand command = new AliasCommand("gm", registry, commandMap);

    List<String> result = command.tabComplete(sender, "gm", new String[] {"s"});

    assertTrue(result.isEmpty());
  }
}
