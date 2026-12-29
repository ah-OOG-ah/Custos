package klaxon.klaxon.custos.mutate;

import klaxon.klaxon.custos.mutate.tree.Node;

/// A Universal Config Tree is a generalized tree, capable of representing any configuration file... in theory.
/// In practice? We'll see.
public class UCT extends Node.Group {
    public UCT() {
        super("Root");
    }

    /// Merges the given UCT into this one.
    public void mutate(UCT mutator) {
        mutator.stream().forEach(kn -> mutate(kn.key(), kn.value()));
    }
}
