package klaxon.klaxon.custos.mutate;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public enum Mutations {
    FORGE(".cfg");

    private static final Map<String, Mutations> REVERSES = Arrays.stream(values())
            .collect(Collectors.toMap(m -> m.suffix, m -> m));

    final String suffix;

    Mutations(String suffix) {
        this.suffix = suffix;
    }

    public String mutate(String baseText, String mutation) {
        return "";
    }

    public static Mutations fromExtension(String filename) {
        var extension = filename.substring(filename.lastIndexOf("."));
        return REVERSES.get(extension);
    }
}
