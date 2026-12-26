package klaxon.klaxon.custos;

import java.util.Set;

public class Names {
    public static final String REMOVE_FILE = ".custosremove";
    public static final String IGNORE_FILE = ".custosignore";

    public static final Set<String> RESERVED_NAMES = Set.of(REMOVE_FILE, IGNORE_FILE);

    // Suffixes

    public static final String MUTATION_SFX = ".custos";
    public static String trimSfx(String value, String suffix) {
        return value.substring(0, value.length() - suffix.length());
    }
}
