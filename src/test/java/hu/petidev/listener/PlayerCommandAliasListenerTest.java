package hu.petidev.listener;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

import hu.petidev.alias.AliasRegistry;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Collections;
import java.util.logging.Logger;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

class PlayerCommandAliasListenerTest {

  private static final Logger LOGGER =
      Logger.getLogger(PlayerCommandAliasListenerTest.class.getName());

  @TempDir
  File tempDir;

  private AliasRegistry registryWith(String yaml) throws IOException {
    File file = new File(tempDir, "aliases.yml");
    Files.writeString(file.toPath(), yaml);
    AliasRegistry registry = new AliasRegistry(file, LOGGER);
    registry.reload();
    return registry;
  }

  private Player mockPlayer() {
    Player player = Mockito.mock(Player.class);
    Server server = Mockito.mock(Server.class);
    when(player.getServer()).thenReturn(server);
    when(server.getOnlinePlayers()).thenReturn(Collections.emptySet());
    return player;
  }

  @Test
  void aliasHitCancelsEventAndDispatchesRealCommandWithArgs() throws IOException {
    AliasRegistry registry = registryWith("aliases:\n  gamemode:\n    - gm\n");
    PlayerCommandAliasListener listener = new PlayerCommandAliasListener(registry);
    Player player = mockPlayer();
    PlayerCommandPreprocessEvent event =
        new PlayerCommandPreprocessEvent(player, "/gm survival");

    try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
      listener.onPlayerCommand(event);
      assertEquals(true, event.isCancelled());
      bukkit.verify(() -> Bukkit.dispatchCommand(player, "gamemode survival"));
    }
  }

  @Test
  void aliasHitWithNoArgsDispatchesBareCommandNoTrailingSpace() throws IOException {
    AliasRegistry registry = registryWith("aliases:\n  gamemode:\n    - gm\n");
    PlayerCommandAliasListener listener = new PlayerCommandAliasListener(registry);
    Player player = mockPlayer();
    PlayerCommandPreprocessEvent event = new PlayerCommandPreprocessEvent(player, "/gm");

    try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
      listener.onPlayerCommand(event);
      bukkit.verify(() -> Bukkit.dispatchCommand(player, "gamemode"));
    }
  }

  @Test
  void aliasMissLeavesEventUncancelledAndDoesNotDispatch() throws IOException {
    AliasRegistry registry = registryWith("aliases:\n  gamemode:\n    - gm\n");
    PlayerCommandAliasListener listener = new PlayerCommandAliasListener(registry);
    Player player = mockPlayer();
    PlayerCommandPreprocessEvent event =
        new PlayerCommandPreprocessEvent(player, "/gamemode survival");

    try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
      listener.onPlayerCommand(event);
      assertFalse(event.isCancelled());
      bukkit.verify(
          () -> Bukkit.dispatchCommand(Mockito.any(CommandSender.class), Mockito.anyString()),
          never());
    }
  }

  @Test
  void matchIsCaseInsensitive() throws IOException {
    AliasRegistry registry = registryWith("aliases:\n  gamemode:\n    - gm\n");
    PlayerCommandAliasListener listener = new PlayerCommandAliasListener(registry);
    Player player = mockPlayer();
    PlayerCommandPreprocessEvent event = new PlayerCommandPreprocessEvent(player, "/GM survival");

    try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
      listener.onPlayerCommand(event);
      bukkit.verify(() -> Bukkit.dispatchCommand(player, "gamemode survival"));
    }
  }

  @Test
  void handlesExtraWhitespaceBetweenLabelAndArgs() throws IOException {
    AliasRegistry registry = registryWith("aliases:\n  gamemode:\n    - gm\n");
    PlayerCommandAliasListener listener = new PlayerCommandAliasListener(registry);
    Player player = mockPlayer();
    PlayerCommandPreprocessEvent event =
        new PlayerCommandPreprocessEvent(player, "/gm    survival   now");

    try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
      listener.onPlayerCommand(event);
      bukkit.verify(() -> Bukkit.dispatchCommand(player, "gamemode survival   now"));
    }
  }

  @Test
  void dispatchedCommandNeverHasLeadingSlash() throws IOException {
    AliasRegistry registry = registryWith("aliases:\n  gamemode:\n    - gm\n");
    PlayerCommandAliasListener listener = new PlayerCommandAliasListener(registry);
    Player player = mockPlayer();
    PlayerCommandPreprocessEvent event =
        new PlayerCommandPreprocessEvent(player, "/gm survival");

    try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
      listener.onPlayerCommand(event);
      bukkit.verify(() -> Bukkit.dispatchCommand(
          Mockito.eq(player), Mockito.argThat(arg -> !arg.startsWith("/"))));
    }
  }
}
