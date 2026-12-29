package klaxon.klaxon.custos.mutate;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Stack;
import java.util.stream.Stream;
import klaxon.klaxon.custos.mutate.tree.Node;

/// A Universal Config Tree is a generalized tree, capable of representing any configuration file... in theory.
/// In practice? We'll see.
public class UCT extends Node.Group {
    public UCT() {
        super("Root");
    }

    public enum Mutation {
        REPLACE("="), APPEND("+"), SUBTRACT("-");

        public final String charr;
        Mutation(String charr) {
            this.charr = charr;
        }

        public static Mutation fromChar(String charr) {
            return switch (charr) {
                case "=" -> REPLACE;
                case "+" -> APPEND;
                case "-" -> SUBTRACT;
                default -> throw new IllegalArgumentException(charr + " is not a mutator");
            };
        }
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
