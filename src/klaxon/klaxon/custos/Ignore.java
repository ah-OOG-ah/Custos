package klaxon.klaxon.custos;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

public class Ignore {
    private final List<Pattern> patterns;

    public sealed interface Pattern {
        boolean matches(Path file);

        static Pattern parseLine(String line) {
            if (line.isBlank()) return null;
            if (line.startsWith("#")) return null;

            line = stripTrailing(line);
            if (line.startsWith("\\#")) line = line.substring(1);

            return new Simple(Path.of(line));
        }

        java.util.regex.Pattern SPACE_REMOVER = java.util.regex.Pattern.compile("(?<!\\\\) *$");
        /// Remove trailing non-escaped space.
        private static String stripTrailing(String input) {
            return SPACE_REMOVER.matcher(input).replaceFirst("");
        }
    }

    private record Simple(Path file) implements Pattern {
        public boolean matches(Path file) { return file.startsWith(this.file); }
    }

    Ignore(List<Pattern> patterns) {
        this.patterns = patterns;
    }

    public Ignore(Path file) {
        List<String> text;
        try {
            text = Files.readAllLines(file);
        } catch (NoSuchFileException e) {
            text = List.of();
        } catch (IOException e) {
            IO.println("[WARN] failed to read .custosignore!");
            throw new RuntimeException(e);
        }

        this(text.stream()
                .map(Pattern::parseLine)
                .filter(Objects::nonNull)
                .toList());
    }

    /// @return true if this file is matched by the ignore file.
    public boolean ignored(Path path) {
        for (var pattern : patterns)
            if (pattern.matches(path))
                return true;
        return false;
    }
}
