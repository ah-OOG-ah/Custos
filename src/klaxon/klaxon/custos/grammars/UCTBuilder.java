package klaxon.klaxon.custos.grammars;

import klaxon.klaxon.custos.mutate.tree.Node;
import org.antlr.v4.runtime.Parser;

public interface UCTBuilder {
    /// Register the builder with the given parser, and reset the internal state.
    void accept(Parser uct);
    /// Retrieve the built UCT.
    /// @throws IllegalStateException if no file has been parsed since last reset.
    Node.Group getResult();
}
