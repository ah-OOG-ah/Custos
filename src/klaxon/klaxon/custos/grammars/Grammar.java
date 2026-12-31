package klaxon.klaxon.custos.grammars;

import static org.antlr.v4.runtime.CharStreams.fromString;

import klaxon.klaxon.custos.mutate.tree.Node;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Lexer;

public abstract class Grammar {
    /// Parse the given string, modify it with the mutation, and return the merged result.
    public String  parseUCT(String base, String mutation) {
        var parser = getParser(new CommonTokenStream(getLexer(fromString(base))));

        // Second: walk the tree and turn it into a UCT
        var walker = getWalker(new Node.Group("Root"));
        walker.accept(parser);
        parser.parse();

        // Third: walk the mutation tree, and mutate the UCT as we go.
        var mutParser = getParser(new CommonTokenStream(getLexer(fromString(mutation))));
        walker.accept(mutParser);
        mutParser.isMutator = true;
        mutParser.parse();

        return getDumper().dumpChildren(walker.getResult());
    }

    abstract Lexer getLexer(CharStream chars);
    abstract FileParser getParser(CommonTokenStream tokens);
    abstract UCTBuilder getWalker(Node.Group root);
    abstract BaseDumper getDumper();
}
