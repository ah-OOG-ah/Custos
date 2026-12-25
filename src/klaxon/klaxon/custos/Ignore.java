package klaxon.klaxon.custos;

import static java.util.stream.Collectors.toUnmodifiableList;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

public class Ignore {
    private final List<Pattern> patterns;

    public sealed interface Pattern {
        static Pattern parseLine(String line) {
            if (line.isBlank()) return null;
            if (line.startsWith("#")) return null;

            line = stripTrailing(line);

            return new Simple(line);
        }

        java.util.regex.Pattern SPACE_REMOVER = java.util.regex.Pattern.compile("(?<!\\\\) *$");
        /// Remove trailing non-escaped space.
        private static String stripTrailing(String input) {
            return SPACE_REMOVER.matcher(input).replaceFirst("");
        }
    }

    private record Simple(String file) implements Pattern {}

    Ignore(List<Pattern> patterns) {
        this.patterns = patterns;
    }

    public Ignore(Path file) {
        List<String> text;
        try {
            text = Files.readAllLines(file);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        this(text.stream()
                .map(Pattern::parseLine)
                .filter(Objects::nonNull)
                .toList());
    }
}
