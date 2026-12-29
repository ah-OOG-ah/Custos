package klaxon.klaxon.custos.mutate;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;
import klaxon.klaxon.custos.grammars.ForgeCfgDumper;
import klaxon.klaxon.custos.grammars.ForgeCfgWalker;
import klaxon.klaxon.custos.grammars.forgecfg.ForgeCfgLexer;
import klaxon.klaxon.custos.grammars.forgecfg.ForgeCfgParser;
import klaxon.klaxon.custos.mutate.tree.Node;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

public enum Mutations {
    FORGE(".cfg");

    private static final Map<String, Mutations> REVERSES = Arrays.stream(values())
            .collect(Collectors.toMap(m -> m.suffix, m -> m));

    final String suffix;

    Mutations(String suffix) {
        this.suffix = suffix;
    }

    public String mutate(String baseText, String mutation) {
        // First: parse the config into a tree
        var input = CharStreams.fromString(baseText);
        var lexer = new ForgeCfgLexer(input);
        var tokens = new CommonTokenStream(lexer);
        var parser = new ForgeCfgParser(tokens);

        // Second: walk the tree and turn it into a UCT
        var walker = new ForgeCfgWalker(new Node.Group("Root"));
        parser.addParseListener(walker);
        parser.file();
        var uct = walker.getResult();

        // Third: walk the mutation tree, and mutate the UCT as we go.
        var mutWalker = new ForgeCfgWalker(uct);
        var mutParser = new ForgeCfgParser(new CommonTokenStream(new ForgeCfgLexer(CharStreams.fromString(mutation))));
        mutParser.addParseListener(mutWalker);
        mutParser.isMutator = true;
        mutParser.file();

        return ForgeCfgDumper.dumpChildren(uct);
    }

    public static Mutations fromExtension(String filename) {
        var extension = filename.substring(filename.lastIndexOf("."));
        return REVERSES.get(extension);
    }
}
