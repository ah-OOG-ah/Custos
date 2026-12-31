package klaxon.klaxon.custos.grammars;

import klaxon.klaxon.custos.grammars.forgecfg.ForgeCfgLexer;
import klaxon.klaxon.custos.grammars.forgecfg.ForgeCfgParser;
import klaxon.klaxon.custos.mutate.tree.Node;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Lexer;

public class ForgeCfg extends Grammar {
    @Override
    Lexer getLexer(CharStream chars) {
        return new ForgeCfgLexer(chars);
    }

    @Override
    FileParser getParser(CommonTokenStream tokens) {
        return new ForgeCfgParser(tokens);
    }

    @Override
    UCTBuilder getWalker(Node.Group root) {
        return new ForgeCfgWalker(root);
    }

    @Override
    BaseDumper getDumper() {
        return new ForgeCfgDumper();
    }
}
