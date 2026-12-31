package klaxon.klaxon.custos.mutate;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;
import klaxon.klaxon.custos.grammars.ForgeCfg;
import klaxon.klaxon.custos.grammars.Grammar;
import klaxon.klaxon.custos.grammars.SUTxt;

public enum Mutations {
    FORGE(".cfg", new ForgeCfg()),
    SUTXT(".txt", new SUTxt());

    private static final Map<String, Mutations> REVERSES = Arrays.stream(values())
            .collect(Collectors.toMap(m -> m.suffix, m -> m));

    final String suffix;
    public final Grammar grammar;

    Mutations(String suffix, Grammar grammar) {
        this.suffix = suffix;
        this.grammar = grammar;
    }

    public static Mutations fromExtension(String filename) {
        var extension = filename.substring(filename.lastIndexOf("."));
        return REVERSES.get(extension);
    }
}
