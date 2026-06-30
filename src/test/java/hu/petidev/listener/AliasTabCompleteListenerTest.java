package hu.petidev.listener;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import hu.petidev.alias.AliasRegistry;
import hu.petidev.internal.CommandMapLookup;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.logging.Logger;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.event.server.TabCompleteEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;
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
  void forwardsToRealCommandCompleterOnMatch() throws IOException {
    AliasRegistry registry = registryWith("aliases:\n  gamemode:\n    - gm\n");
    AliasTabCompleteListener listener = new AliasTabCompleteListener(registry, LOGGER);
    CommandSender sender = Mockito.mock(CommandSender.class);
    Command command = Mockito.mock(Command.class);
    List<String> expected = List.of("survival", "creative");
    when(command.tabComplete(eq(sender), eq("gamemode"), eq(new String[] {"s"})))
        .thenReturn(expected);
    TabCompleteEvent event = new TabCompleteEvent(sender, "/gm s", List.of());

    try (MockedStatic<CommandMapLookup> lookup = mockStatic(CommandMapLookup.class)) {
      lookup.when(() -> CommandMapLookup.find(eq("gamemode"), any(Logger.class)))
          .thenReturn(command);
      listener.onTabComplete(event);
      assertEquals(expected, event.getCompletions());
    }
  }

  @Test
  void leavesCompletionsUntouchedOnAliasMiss() throws IOException {
    AliasRegistry registry = registryWith("aliases:\n  gamemode:\n    - gm\n");
    AliasTabCompleteListener listener = new AliasTabCompleteListener(registry, LOGGER);
    CommandSender sender = Mockito.mock(CommandSender.class);
    List<String> original = List.of("Steve");
    TabCompleteEvent event = new TabCompleteEvent(sender, "/gamemode s", original);

    listener.onTabComplete(event);

    assertEquals(original, event.getCompletions());
  }

  @Test
  void ignoresBufferStillTypingLabel() throws IOException {
    AliasRegistry registry = registryWith("aliases:\n  gamemode:\n    - gm\n");
    AliasTabCompleteListener listener = new AliasTabCompleteListener(registry, LOGGER);
    CommandSender sender = Mockito.mock(CommandSender.class);
    List<String> original = List.of("gm");
    TabCompleteEvent event = new TabCompleteEvent(sender, "/gm", original);

    listener.onTabComplete(event);

    assertEquals(original, event.getCompletions());
  }

  @Test
  void ignoresNonCommandChatBuffer() throws IOException {
    AliasRegistry registry = registryWith("aliases:\n  gamemode:\n    - gm\n");
    AliasTabCompleteListener listener = new AliasTabCompleteListener(registry, LOGGER);
    CommandSender sender = Mockito.mock(CommandSender.class);
    List<String> original = List.of("Steve");
    TabCompleteEvent event = new TabCompleteEvent(sender, "hello there", original);

    listener.onTabComplete(event);

    assertEquals(original, event.getCompletions());
  }
}
