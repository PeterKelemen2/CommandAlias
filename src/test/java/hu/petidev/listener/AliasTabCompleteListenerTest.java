package hu.petidev.listener;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import com.destroystokyo.paper.event.server.AsyncTabCompleteEvent;
import hu.petidev.alias.AliasRegistry;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.logging.Logger;
import org.bukkit.command.Command;
import org.bukkit.command.CommandMap;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;

class AliasTabCompleteListenerTest {

  private static final Logger LOGGER =
      Logger.getLogger(AliasTabCompleteListenerTest.class.getName());

  @TempDir
  File tempDir;

  private AliasRegistry registryWith(String yaml) throws IOException {
    File file = new File(tempDir, "aliases.yml");
    Files.writeString(file.toPath(), yaml);
    AliasRegistry registry = new AliasRegistry(file, LOGGER);
    registry.reload();
    return registry;
  }

  @Test
  void forwardsToRealCommandCompleterOnMatchAndMarksHandled() throws IOException {
    AliasRegistry registry = registryWith("aliases:\n  gamemode:\n    - gm\n");
    CommandMap commandMap = Mockito.mock(CommandMap.class);
    Command real = Mockito.mock(Command.class);
    when(commandMap.getCommand("gamemode")).thenReturn(real);
    CommandSender sender = Mockito.mock(CommandSender.class);
    List<String> expected = List.of("survival", "creative");
    when(real.tabComplete(sender, "gamemode", new String[] {"s"})).thenReturn(expected);
    AliasTabCompleteListener listener = new AliasTabCompleteListener(registry, commandMap);
    AsyncTabCompleteEvent event = new AsyncTabCompleteEvent(sender, "/gm s", true, null);

    listener.onAsyncTabComplete(event);

    assertEquals(expected, event.getCompletions());
    assertTrue(event.isHandled());
  }

  @Test
  void leavesEventUnhandledOnAliasMiss() throws IOException {
    AliasRegistry registry = registryWith("aliases:\n  gamemode:\n    - gm\n");
    CommandMap commandMap = Mockito.mock(CommandMap.class);
    CommandSender sender = Mockito.mock(CommandSender.class);
    AliasTabCompleteListener listener = new AliasTabCompleteListener(registry, commandMap);
    AsyncTabCompleteEvent event = new AsyncTabCompleteEvent(sender, "/gamemode s", true, null);

    listener.onAsyncTabComplete(event);

    assertFalse(event.isHandled());
  }

  @Test
  void ignoresNonCommandBuffer() throws IOException {
    AliasRegistry registry = registryWith("aliases:\n  gamemode:\n    - gm\n");
    CommandMap commandMap = Mockito.mock(CommandMap.class);
    CommandSender sender = Mockito.mock(CommandSender.class);
    AliasTabCompleteListener listener = new AliasTabCompleteListener(registry, commandMap);
    AsyncTabCompleteEvent event = new AsyncTabCompleteEvent(sender, "hello there", false, null);

    listener.onAsyncTabComplete(event);

    assertFalse(event.isHandled());
  }

  @Test
  void ignoresBufferStillTypingLabel() throws IOException {
    AliasRegistry registry = registryWith("aliases:\n  gamemode:\n    - gm\n");
    CommandMap commandMap = Mockito.mock(CommandMap.class);
    CommandSender sender = Mockito.mock(CommandSender.class);
    AliasTabCompleteListener listener = new AliasTabCompleteListener(registry, commandMap);
    AsyncTabCompleteEvent event = new AsyncTabCompleteEvent(sender, "/gm", true, null);

    listener.onAsyncTabComplete(event);

    assertFalse(event.isHandled());
  }

  @Test
  void leavesEventUnhandledWhenRealCommandNotFound() throws IOException {
    AliasRegistry registry = registryWith("aliases:\n  gamemode:\n    - gm\n");
    CommandMap commandMap = Mockito.mock(CommandMap.class);
    when(commandMap.getCommand("gamemode")).thenReturn(null);
    CommandSender sender = Mockito.mock(CommandSender.class);
    AliasTabCompleteListener listener = new AliasTabCompleteListener(registry, commandMap);
    AsyncTabCompleteEvent event = new AsyncTabCompleteEvent(sender, "/gm s", true, null);

    listener.onAsyncTabComplete(event);

    assertFalse(event.isHandled());
  }
}
