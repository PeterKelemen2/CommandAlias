package hu.petidev.alias;

import java.util.Locale;

/**
 * Holds the parsed label and argument tail of a raw command line.
 */
public final class CommandLine {

  private final String label;
  private final String args;

  private CommandLine(String label, String args) {
    this.label = label;
    this.args = args;
  }

  /**
   * Splits a raw command line into a lower-cased label and the raw argument tail.
   *
   * <p>A single leading {@code /} is stripped before splitting, so this works for both
   * slash-prefixed player input and slash-less console/tab-complete input. Only leading
   * whitespace and the label/argument boundary are normalized; trailing and internal whitespace
   * inside the argument tail is preserved verbatim, including a trailing space that signals the
   * start of a new, not-yet-typed argument during tab-completion.
   *
   * @param raw the raw command text, with or without a leading slash
   * @return the parsed label and argument tail
   */
  public static CommandLine parse(String raw) {
    String stripped = raw.startsWith("/") ? raw.substring(1) : raw;
    String[] parts = stripped.replaceFirst("^\\s+", "").split("\\s+", 2);
    String label = parts[0].toLowerCase(Locale.ROOT);
    String args = parts.length > 1 ? parts[1] : "";
    return new CommandLine(label, args);
  }

  /**
   * Returns the lower-cased command label.
   *
   * @return the label
   */
  public String getLabel() {
    return label;
  }

  /**
   * Returns the raw argument tail, or an empty string if there were no arguments.
   *
   * @return the argument tail
   */
  public String getArgs() {
    return args;
  }
}
