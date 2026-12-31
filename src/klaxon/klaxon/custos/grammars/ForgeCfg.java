package klaxon.klaxon.custos.grammars;

import static org.antlr.v4.runtime.CharStreams.fromString;

import klaxon.klaxon.custos.grammars.forgecfg.ForgeCfgLexer;
import klaxon.klaxon.custos.grammars.forgecfg.ForgeCfgParser;
import klaxon.klaxon.custos.mutate.tree.Node;
import org.antlr.v4.runtime.CommonTokenStream;

public class ForgeCfg implements Grammar {
    public String parseUCT(String base, String mutation) {
        var input = fromString(base);
        var lexer = new ForgeCfgLexer(input);
        var tokens = new CommonTokenStream(lexer);
        var parser = new ForgeCfgParser(tokens);

        // Second: walk the tree and turn it into a UCT
        var walker = new ForgeCfgWalker(new Node.Group("Root"));
        walker.accept(parser);
        parser.file();

        // Third: walk the mutation tree, and mutate the UCT as we go.
        var mutParser = new ForgeCfgParser(new CommonTokenStream(new ForgeCfgLexer(fromString(mutation))));
        walker.accept(mutParser);
        mutParser.isMutator = true;
        mutParser.file();

        return new ForgeCfgDumper().dumpChildren(walker.getResult());
    }
}
