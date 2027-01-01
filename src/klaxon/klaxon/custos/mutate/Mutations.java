package klaxon.klaxon.custos.mutate;

import static java.util.regex.Pattern.compile;

import java.util.regex.Pattern;
import klaxon.klaxon.custos.grammars.ForgeCfg;
import klaxon.klaxon.custos.grammars.Grammar;
import klaxon.klaxon.custos.grammars.InstanceCfg;
import klaxon.klaxon.custos.grammars.SUTxt;

/// Mutations are processed in order - the first to match the file wins.
public enum Mutations {
    INSTANCE_CFG(compile("instance\\.cfg$"), new InstanceCfg()),
    FORGE(compile("\\.cfg$"), new ForgeCfg()),
    SUTXT(compile("\\.txt$"), new SUTxt());

    final Pattern pattern;
    public final Grammar grammar;

    Mutations(Pattern pattern, Grammar grammar) {
        this.pattern = pattern;
        this.grammar = grammar;
    }

    public static Mutations fromFilename(String filename) {
        for (var mut : values())
            if (mut.pattern.matcher(filename).find())
                return mut;
        return null;
    }
}
