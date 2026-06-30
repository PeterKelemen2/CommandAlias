package hu.petidev.listener;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;

import hu.petidev.alias.AliasRegistry;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.logging.Logger;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.event.server.ServerCommandEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

class ServerCommandAliasListenerTest {

  private static final Logger LOGGER =
      Logger.getLogger(ServerCommandAliasListenerTest.class.getName());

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
  void aliasHitCancelsEventAndDispatchesRealCommandWithArgs() throws IOException {
    AliasRegistry registry = registryWith("aliases:\n  gamemode:\n    - gm\n");
    ServerCommandAliasListener listener = new ServerCommandAliasListener(registry);
    CommandSender sender = Mockito.mock(CommandSender.class);

    try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
      ServerCommandEvent event = new ServerCommandEvent(sender, "gm survival");
      listener.onServerCommand(event);
      bukkit.verify(() -> Bukkit.dispatchCommand(sender, "gamemode survival"));
    }
  }

  @Test
  void aliasMissLeavesEventUncancelledAndDoesNotDispatch() throws IOException {
    AliasRegistry registry = registryWith("aliases:\n  gamemode:\n    - gm\n");
    ServerCommandAliasListener listener = new ServerCommandAliasListener(registry);
    CommandSender sender = Mockito.mock(CommandSender.class);

    try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
      ServerCommandEvent event = new ServerCommandEvent(sender, "gamemode survival");
      listener.onServerCommand(event);
      assertFalse(event.isCancelled());
      bukkit.verify(
          () -> Bukkit.dispatchCommand(Mockito.any(CommandSender.class), Mockito.anyString()),
          never());
    }
  }

  @Test
  void matchIsCaseInsensitive() throws IOException {
    AliasRegistry registry = registryWith("aliases:\n  gamemode:\n    - gm\n");
    ServerCommandAliasListener listener = new ServerCommandAliasListener(registry);
    CommandSender sender = Mockito.mock(CommandSender.class);

    try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
      ServerCommandEvent event = new ServerCommandEvent(sender, "GM survival");
      listener.onServerCommand(event);
      bukkit.verify(() -> Bukkit.dispatchCommand(sender, "gamemode survival"));
    }
  }

  @Test
  void noLeadingSlashNeededForConsoleCommands() throws IOException {
    AliasRegistry registry = registryWith("aliases:\n  gamemode:\n    - gm\n");
    ServerCommandAliasListener listener = new ServerCommandAliasListener(registry);
    CommandSender sender = Mockito.mock(CommandSender.class);

    try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
      ServerCommandEvent event = new ServerCommandEvent(sender, "gm");
      listener.onServerCommand(event);
      bukkit.verify(() -> Bukkit.dispatchCommand(sender, "gamemode"));
    }
  }
}
