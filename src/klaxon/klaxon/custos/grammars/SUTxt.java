package klaxon.klaxon.custos.grammars;

import klaxon.klaxon.custos.grammars.sutxt.SUTxtLexer;
import klaxon.klaxon.custos.grammars.sutxt.SUTxtParser;
import klaxon.klaxon.custos.mutate.tree.Node;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Lexer;

public class SUTxt extends Grammar {
    @Override
    Lexer getLexer(CharStream chars) {
        return new SUTxtLexer(chars);
    }

    @Override
    FileParser getParser(CommonTokenStream tokens) {
        return new SUTxtParser(tokens);
    }

    @Override
    UCTBuilder getWalker(Node.Group root) {
        return new SUTxtWalker(root);
    }

    @Override
    BaseDumper getDumper() {
        return new SUTxtDumper();
    }
}
