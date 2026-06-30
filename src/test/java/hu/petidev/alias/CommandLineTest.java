package hu.petidev.alias;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CommandLineTest {

  @Test
  void splitsLabelAndSingleArg() {
    CommandLine parsed = CommandLine.parse("/gm survival");
    assertEquals("gm", parsed.getLabel());
    assertEquals("survival", parsed.getArgs());
  }

  @Test
  void labelOnlyHasEmptyArgs() {
    CommandLine parsed = CommandLine.parse("/gm");
    assertEquals("gm", parsed.getLabel());
    assertEquals("", parsed.getArgs());
  }

  @Test
  void stripsLeadingSlash() {
    CommandLine parsed = CommandLine.parse("/gm survival");
    assertEquals("gm", parsed.getLabel());
  }

  @Test
  void handlesNoLeadingSlashForConsoleInput() {
    CommandLine parsed = CommandLine.parse("gm survival");
    assertEquals("gm", parsed.getLabel());
    assertEquals("survival", parsed.getArgs());
  }

  @Test
  void lowercasesLabelButNotArgs() {
    CommandLine parsed = CommandLine.parse("/GM Survival");
    assertEquals("gm", parsed.getLabel());
    assertEquals("Survival", parsed.getArgs());
  }

  @Test
  void collapsesMultipleSpacesBetweenLabelAndArgs() {
    CommandLine parsed = CommandLine.parse("/gm    survival");
    assertEquals("gm", parsed.getLabel());
    assertEquals("survival", parsed.getArgs());
  }

  @Test
  void preservesInternalWhitespaceWithinArgs() {
    CommandLine parsed = CommandLine.parse("/tell Steve  hello   there");
    assertEquals("tell", parsed.getLabel());
    assertEquals("Steve  hello   there", parsed.getArgs());
  }

  @Test
  void preservesTrailingSpaceSignalingNewArgument() {
    CommandLine parsed = CommandLine.parse("/gm survival ");
    assertEquals("survival ", parsed.getArgs());
  }

  @Test
  void emptyAfterLabelWithTrailingSpaceYieldsEmptyArgs() {
    CommandLine parsed = CommandLine.parse("/gm ");
    assertEquals("gm", parsed.getLabel());
    assertEquals("", parsed.getArgs());
  }

  @Test
  void blankInputYieldsEmptyLabelAndArgs() {
    CommandLine parsed = CommandLine.parse("/   ");
    assertEquals("", parsed.getLabel());
    assertEquals("", parsed.getArgs());
  }
}
