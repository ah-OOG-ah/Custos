package klaxon.klaxon.custos.mutate.tree;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/// The nodes in a UCT. Note: for ease of printing, every node adds a preceding newline when toString()ed.
public interface Node {
    String name();
    void mutate(Node value);
    List<Comment> comments();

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

    record Comment(String value) {}

    abstract class AbstractNode implements Node {
        public final String name;
        public final List<Comment> comments;

        public AbstractNode(String name, List<Comment> comments) {
            this.name = name;
            this.comments = comments;
        }

        @Override public String name() { return name; }
        @Override public List<Comment> comments() { return comments; }

        @Override
        public String toString() {
            if (comments.isEmpty()) return "";
            var builder = new StringBuilder();
            for (var comment : comments) {
                if (comment.value.contains("\n"))
                    builder.append("\nComment[\n\t")
                        .append(comment.value.replace("\n", "\n\t"))
                        .append("\n]");
                else
                    builder.append("\nComment[").append(comment.value).append("]");
            }
            return builder.toString();
        }
    }

    class Group extends AbstractNode {
        private final ArrayList<Node> children = new ArrayList<>();

        public Group(String name) {
            this(name, List.of());
        }

        public Group(String name, List<Comment> comments) {
            super(name, comments);
        }

        @Override
        public String toString() {
            var builder = new StringBuilder(super.toString());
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

        /// Return a stream of all descendants in depth-first order, tagged with their keys.
        public Stream<KeyedNode> stream() {
            return children.stream().flatMap(n -> {
                if (n instanceof Group g)
                    return Stream.concat(
                            Stream.of(new KeyedNode(g)),
                            g.stream().peek(kn -> kn.key.add(g.name)));
                return Stream.of(new KeyedNode(n));
            });
        }

        /// Change the value of a node or create one.
        /// @param key The key to the node in reverse order; i.e. the first element is the parent's name, and the last
        ///            is the oldest ancestor.
        /// @throws IllegalArgumentException if the value is of a different type to a present node.
        /// @throws IllegalArgumentException if the path is illegal (i.e. ).
        public void mutate(List<String> key, Node value) {
            if (key.isEmpty()) {
                var node = get(value.name());
                if (node == null) children.add(value);
                else node.mutate(value);
                return;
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

        @Override
        public void mutate(Node node) {
            if (!(node instanceof Group))
                throw new IllegalArgumentException("Cannot set group to non-group!");
            // Do nothing, groups have no info to set.
        }
    }

    class BoolCfg extends AbstractNode {
        public boolean value = false;

        public BoolCfg(String name, List<Comment> comments) {
            super(name, comments);
        }

        @Override
        public String toString() {
            return super.toString() + "\nBoolCfg[" + name + "]=" + value;
        }

        @Override
        public void mutate(Node node) {
            if (!(node instanceof BoolCfg cfg))
                throw new IllegalArgumentException("Cannot set bool config to non-bool-config!");
            value = cfg.value;
        }
    }

    class IntCfg extends AbstractNode {
        public int value = 0;

        public IntCfg(String name, List<Comment> comments) {
            super(name, comments);
        }

        @Override
        public String toString() {
            return super.toString() + "\nIntCfg[" + name + "]=" + value;
        }

        @Override
        public void mutate(Node node) {
            if (!(node instanceof IntCfg cfg))
                throw new IllegalArgumentException("Cannot set int config to non-int-config!");
            value = cfg.value;
        }
    }

    class StrCfg extends AbstractNode {
        public String value = "";

        public StrCfg(String name, List<Comment> comments) {
            super(name, comments);
        }

        @Override
        public String toString() {
            return super.toString() + "\nStrCfg[" + name + "]=" + value;
        }

        @Override
        public void mutate(Node node) {
            if (!(node instanceof StrCfg cfg))
                throw new IllegalArgumentException("Cannot set string config to non-string-config!");
            value = cfg.value;
        }
    }

    class StrListCfg extends AbstractNode {
        private final List<String> value;
        public Mutation mut = null;

        public StrListCfg(String name, List<Comment> comments, List<String> value) {
            super(name, comments);
            this.value = value;
        }

        @Override
        public String toString() {
            var builder = new StringBuilder(super.toString());
            builder.append("\nStrListCfg[").append(mut == null ? "" : mut.charr).append("|").append(name).append("]={");
            for (var s : value) {
                builder.append("\n\t").append(s).append(",");
            }
            builder.deleteCharAt(builder.length() - 1);
            builder.append("\n}");
            return builder.toString();
        }

        @Override
        public void mutate(Node node) {
            if (!(node instanceof StrListCfg cfg))
                throw new IllegalArgumentException("Cannot set string list config to non-string-list-config!");
            switch (cfg.mut) {
                case APPEND -> value.addAll(cfg.value);
                case SUBTRACT -> value.removeAll(cfg.value);
                default -> { value.clear(); value.addAll(cfg.value); }
            }
        }
    }

    record KeyedNode(List<String> key, Node value) {
        public KeyedNode(Node value) {
            this(new ArrayList<>(), value);
        }
    }
}
