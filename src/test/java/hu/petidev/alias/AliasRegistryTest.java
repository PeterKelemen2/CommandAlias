package hu.petidev.alias;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Set;
import java.util.logging.Logger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AliasRegistryTest {

  private static final Logger LOGGER = Logger.getLogger(AliasRegistryTest.class.getName());

  @TempDir
  File tempDir;

  private File write(String contents) throws IOException {
    File file = new File(tempDir, "aliases.yml");
    Files.writeString(file.toPath(), contents);
    return file;
  }

  @Test
  void reloadOnMissingFileYieldsEmptyMapNotException() {
    AliasRegistry registry = new AliasRegistry(new File(tempDir, "missing.yml"), LOGGER);
    assertEquals(0, registry.reload());
    assertNull(registry.resolve("gm"));
  }

  @Test
  void reloadReadsFileContents() throws IOException {
    File file = write("aliases:\n  gamemode:\n    - gm\n");
    AliasRegistry registry = new AliasRegistry(file, LOGGER);
    assertEquals(1, registry.reload());
    assertEquals("gamemode", registry.resolve("gm"));
  }

  @Test
  void reloadPicksUpUpdatedFileContentsWithoutRestart() throws IOException {
    File file = write("aliases:\n  gamemode:\n    - gm\n");
    AliasRegistry registry = new AliasRegistry(file, LOGGER);
    registry.reload();
    assertEquals("gamemode", registry.resolve("gm"));

    Files.writeString(file.toPath(), "aliases:\n  fly:\n    - f\n");
    registry.reload();

    assertNull(registry.resolve("gm"));
    assertEquals("fly", registry.resolve("f"));
  }

  @Test
  void resolveIsCaseInsensitive() throws IOException {
    File file = write("aliases:\n  gamemode:\n    - gm\n");
    AliasRegistry registry = new AliasRegistry(file, LOGGER);
    registry.reload();
    assertEquals("gamemode", registry.resolve("GM"));
  }

  @Test
  void resolveReturnsNullForUnknownTrigger() throws IOException {
    File file = write("aliases:\n  gamemode:\n    - gm\n");
    AliasRegistry registry = new AliasRegistry(file, LOGGER);
    registry.reload();
    assertNull(registry.resolve("nope"));
  }

  @Test
  void sizeMatchesReloadCount() throws IOException {
    File file = write("aliases:\n  gamemode:\n    - gm\n    - gmode\n");
    AliasRegistry registry = new AliasRegistry(file, LOGGER);
    int count = registry.reload();
    assertEquals(count, registry.size());
    assertEquals(2, registry.size());
  }

  @Test
  void triggersReturnsCurrentActiveTriggerSet() throws IOException {
    File file = write("aliases:\n  gamemode:\n    - gm\n    - gmode\n");
    AliasRegistry registry = new AliasRegistry(file, LOGGER);
    registry.reload();
    assertEquals(Set.of("gm", "gmode"), registry.triggers());
  }
}
