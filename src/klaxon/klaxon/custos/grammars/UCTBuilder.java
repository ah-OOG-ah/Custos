package klaxon.klaxon.custos.grammars;

import klaxon.klaxon.custos.mutate.tree.Node;

public interface UCTBuilder {
    /// Replaces the builder's node with the given node. Typically used to mutate an existing tree.
    void accept(Node.Group uct);
    /// Retrieve the built UCT.
    /// @throws IllegalStateException if no file has been parsed since accepting a UCT.
    Node.Group getResult();
}
