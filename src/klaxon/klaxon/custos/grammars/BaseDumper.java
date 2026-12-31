package klaxon.klaxon.custos.grammars;

import klaxon.klaxon.custos.mutate.tree.Node;

public abstract class BaseDumper {
    /// Same as {@link #dumpNode(Node)} but it skips the given node. Otherwise, you get a Root dump. Oops.
    public String dumpChildren(Node.Group node) {
        var builder = new StringBuilder();
        for (var child : node.children)
            builder.append(dumpNode(child));
        return builder.toString().stripLeading();
    }

    public abstract String dumpNode(Node node);
}
