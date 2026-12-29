package klaxon.klaxon.custos.mutate.tree;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import klaxon.klaxon.custos.mutate.UCT;

public interface Node {
    String name();
    void mutate(Node value);

    enum Mutation {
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

    class Group implements Node {
        public final String name;
        private final ArrayList<Node> children = new ArrayList<>();

        public Group(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            var builder = new StringBuilder();
            builder.append("\nGroup[").append(name).append("] {");
            for (var n : children) {
                builder.append(n.toString().replace("\n", "\n\t"));
            }
            builder.append("\n}");
            return builder.toString();
        }

        public Node get(String key) {
            return children.stream()
                    .filter(n -> Objects.equals(n.name(), key))
                    .findAny()
                    .orElse(null);
        }

        /// Change the value of a node or create one.
        /// @param key The key to the node in reverse order; i.e. the first element is the parent's name, and the last
        ///            is the oldest ancestor.
        /// @throws IllegalArgumentException if the value is of a different type to a present node.
        /// @throws IllegalArgumentException if the path is illegal (i.e. ).
        public void mutate(List<String> key, Node value) {
            if (key.isEmpty()) {
                var node = get(value.name());
                node.mutate(value);
            }

            // Key wasn't empty, the node is at least a grandchild
            var next = key.removeLast();
            var node = get(next);
            if (node instanceof Group group) {
                group.mutate(key, value);
            } else if (node == null) {
                var group = new Group(next);
                children.add(group);
                group.mutate(key, value);
            } else {
                throw new IllegalArgumentException("Cannot set node with a non-group ancestor!");
            }
        }

        @Override public String name() { return name; }

        @Override
        public void mutate(Node node) {
            if (!(node instanceof Group))
                throw new IllegalArgumentException("Cannot set group to non-group!");
            // Do nothing, groups have no info to set.
        }
    }

    class BoolCfg implements Node {
        public final String name;
        public boolean value = false;

        public BoolCfg(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "\nBoolCfg[" + name + "]=" + value;
        }

        @Override public String name() { return name; }

        @Override
        public void mutate(Node node) {
            if (!(node instanceof BoolCfg cfg))
                throw new IllegalArgumentException("Cannot set bool config to non-bool-config!");
            value = cfg.value;
        }
    }

    class IntCfg implements Node {
        public final String name;
        public int value = 0;

        public IntCfg(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "\nIntCfg[" + name + "]=" + value;
        }

        @Override public String name() { return name; }

        @Override
        public void mutate(Node node) {
            if (!(node instanceof IntCfg cfg))
                throw new IllegalArgumentException("Cannot set int config to non-int-config!");
            value = cfg.value;
        }
    }

    class StrCfg implements Node {
        public final String name;
        public String value = "";

        public StrCfg(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "\nStrCfg[" + name + "]=" + value;
        }

        @Override public String name() { return name; }

        @Override
        public void mutate(Node node) {
            if (!(node instanceof StrCfg cfg))
                throw new IllegalArgumentException("Cannot set string config to non-string-config!");
            value = cfg.value;
        }
    }

    class StrListCfg implements Node {
        public final String name;
        public List<String> value = new ArrayList<>();
        public UCT.Mutation mut = null;

        public StrListCfg(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            var builder = new StringBuilder();
            builder.append("\nStrListCfg[").append(mut == null ? "" : mut.charr).append("|").append(name).append("]={");
            for (var s : value) {
                builder.append("\n\t").append(s).append(",");
            }
            builder.deleteCharAt(builder.length() - 1);
            builder.append("\n}");
            return builder.toString();
        }

        @Override public String name() { return name; }

        @Override
        public void mutate(Node node) {
            if (!(node instanceof StrListCfg cfg))
                throw new IllegalArgumentException("Cannot set string list config to non-string-list-config!");
            switch (cfg.mut) {
                case APPEND -> value.addAll(cfg.value);
                case SUBTRACT -> value.removeAll(cfg.value);
                default -> value = cfg.value;
            }
        }
    }
}
