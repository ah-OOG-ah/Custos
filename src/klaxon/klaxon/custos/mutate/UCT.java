package klaxon.klaxon.custos.mutate;

import java.util.List;
import klaxon.klaxon.custos.mutate.tree.Node;

/// A Universal Config Tree is a generalized tree, capable of representing any configuration file... in theory.
/// In practice? We'll see.
public class UCT extends Node.Group {
    public UCT() {
        super("Root");
    }

    public Node get(List<String> key) {
        if (key.isEmpty()) throw new IllegalArgumentException();
        var strKey = String.join(".", key);

        Node value = this;
        for (var part : key) {
            if (value == null) return null;
            if (!(value instanceof ParentNode pn))
                throw new IllegalArgumentException(strKey + " is an invalid config key!");
            value = pn.get(part);
        }
        return value;
    }

    /// Merges the given UCT into this one.
    public void mutate(UCT mutator) {

    }
}
