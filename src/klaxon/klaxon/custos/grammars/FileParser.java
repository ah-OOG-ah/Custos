package klaxon.klaxon.custos.grammars;

import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.TokenStream;

public abstract class FileParser extends Parser {
    public boolean isMutator = false;
    public FileParser(TokenStream input) { super(input); }
    public abstract void parse();
}
