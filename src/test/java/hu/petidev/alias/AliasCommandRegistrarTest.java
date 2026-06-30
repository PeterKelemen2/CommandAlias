package hu.petidev.alias;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandMap;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

class AliasCommandRegistrarTest {

  private Plugin mockPlugin() {
    Plugin plugin = Mockito.mock(Plugin.class);
    when(plugin.getName()).thenReturn("CommandAlias");
    return plugin;
  }

  @Test
  void reloadRegistersCommandPerActiveTriggerAndReturnsCount() {
    AliasRegistry registry = Mockito.mock(AliasRegistry.class);
    when(registry.reload()).thenReturn(2);
    when(registry.triggers()).thenReturn(new LinkedHashSet<>(Set.of("gm", "gmode")));
    CommandMap commandMap = Mockito.mock(CommandMap.class);
    when(commandMap.getKnownCommands()).thenReturn(new HashMap<>());
    AliasCommandRegistrar registrar =
        new AliasCommandRegistrar(mockPlugin(), registry, commandMap);

    int count;
    try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
      bukkit.when(Bukkit::getOnlinePlayers).thenReturn(List.of());
      count = registrar.reload();
    }

    assertEquals(2, count);
    verify(commandMap, times(2)).register(eq("commandalias"), any(Command.class));
  }

  @Test
  void reloadRemovesStaleAliasesFromKnownCommandsBeforeReregistering() {
    AliasRegistry registry = Mockito.mock(AliasRegistry.class);
    when(registry.reload()).thenReturn(1);
    when(registry.triggers())
        .thenReturn(new LinkedHashSet<>(Set.of("gm")))
        .thenReturn(new LinkedHashSet<>(Set.of("f")));
    CommandMap commandMap = Mockito.mock(CommandMap.class);
    Map<String, Command> known = new HashMap<>();
    when(commandMap.getKnownCommands()).thenReturn(known);
    Mockito.doAnswer(invocation -> {
      Command command = invocation.getArgument(1);
      known.put(command.getName(), command);
      return true;
    }).when(commandMap).register(anyString(), any(Command.class));
    AliasCommandRegistrar registrar =
        new AliasCommandRegistrar(mockPlugin(), registry, commandMap);

    try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
      bukkit.when(Bukkit::getOnlinePlayers).thenReturn(List.of());
      registrar.reload();
      assertTrue(known.containsKey("gm"));

      registrar.reload();
    }

    assertFalse(known.containsKey("gm"));
    assertTrue(known.containsKey("f"));
  }

  @Test
  void reloadResyncsOnlinePlayersSoTheySeeUpdatedCommandsImmediately() {
    AliasRegistry registry = Mockito.mock(AliasRegistry.class);
    when(registry.reload()).thenReturn(0);
    when(registry.triggers()).thenReturn(Set.of());
    CommandMap commandMap = Mockito.mock(CommandMap.class);
    when(commandMap.getKnownCommands()).thenReturn(new HashMap<>());
    Player player = Mockito.mock(Player.class);
    AliasCommandRegistrar registrar =
        new AliasCommandRegistrar(mockPlugin(), registry, commandMap);

    try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
      bukkit.when(Bukkit::getOnlinePlayers).thenReturn(List.of(player));
      registrar.reload();
    }

    verify(player).updateCommands();
  }
}
