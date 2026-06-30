package hu.petidev.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.logging.Logger;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

class AliasConfigTest {

  private static final Logger LOGGER = Logger.getLogger(AliasConfigTest.class.getName());

  private static YamlConfiguration fromYaml(String yaml) {
    YamlConfiguration config = new YamlConfiguration();
    try {
      config.loadFromString(yaml);
    } catch (org.bukkit.configuration.InvalidConfigurationException e) {
      throw new IllegalStateException(e);
    }
    return config;
  }

  @Test
  void parsesSimpleAliasMapping() {
    Map<String, String> result = AliasConfig.parse(
        fromYaml("aliases:\n  gamemode:\n    - gm\n"), LOGGER);
    assertEquals("gamemode", result.get("gm"));
  }

  @Test
  void parsesMultipleTriggersForOneCommand() {
    Map<String, String> result = AliasConfig.parse(
        fromYaml("aliases:\n  gamemode:\n    - gm\n    - gmode\n"), LOGGER);
    assertEquals("gamemode", result.get("gm"));
    assertEquals("gamemode", result.get("gmode"));
    assertEquals(2, result.size());
  }

  @Test
  void lowercasesTriggersForCaseInsensitiveLookup() {
    Map<String, String> result = AliasConfig.parse(
        fromYaml("aliases:\n  gamemode:\n    - GM\n"), LOGGER);
    assertEquals("gamemode", result.get("gm"));
  }

  @Test
  void emptyConfigYieldsEmptyMap() {
    Map<String, String> result = AliasConfig.parse(fromYaml(""), LOGGER);
    assertTrue(result.isEmpty());
  }

  @Test
  void skipsBlankAliasList() {
    Map<String, String> result = AliasConfig.parse(
        fromYaml("aliases:\n  gamemode: []\n"), LOGGER);
    assertTrue(result.isEmpty());
  }

  @Test
  void skipsBlankTriggerWithinList() {
    Map<String, String> result = AliasConfig.parse(
        fromYaml("aliases:\n  gamemode:\n    - \"\"\n    - gm\n"), LOGGER);
    assertEquals(1, result.size());
    assertEquals("gamemode", result.get("gm"));
  }

  @Test
  void detectsDuplicateTriggerAcrossDifferentCommandsAndKeepsFirst() {
    Map<String, String> result = AliasConfig.parse(
        fromYaml("aliases:\n  gamemode:\n    - gm\n  give:\n    - gm\n"), LOGGER);
    assertEquals("gamemode", result.get("gm"));
    assertEquals(1, result.size());
  }

  @Test
  void dedupesSameTriggerListedTwiceUnderSameCommand() {
    Map<String, String> result = AliasConfig.parse(
        fromYaml("aliases:\n  gamemode:\n    - gm\n    - gm\n"), LOGGER);
    assertEquals(1, result.size());
    assertEquals("gamemode", result.get("gm"));
  }

  @Test
  void malformedAliasesSectionTypeFallsBackToEmptyMap() {
    Map<String, String> result = AliasConfig.parse(
        fromYaml("aliases: \"not-a-section\"\n"), LOGGER);
    assertTrue(result.isEmpty());
  }

  @Test
  void unknownTriggerIsNotPresent() {
    Map<String, String> result = AliasConfig.parse(
        fromYaml("aliases:\n  gamemode:\n    - gm\n"), LOGGER);
    assertNull(result.get("nope"));
  }
}
