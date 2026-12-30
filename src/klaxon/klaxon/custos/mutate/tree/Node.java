package klaxon.klaxon.custos.mutate.tree;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/// The nodes in a UCT. Note: for ease of printing, every node adds a preceding newline when toString()ed.
public sealed abstract class Node {

    public Node(String name, List<Comment> comments) {
        this.name = name;
        this.comments = comments;
    }

    public final String name;
    public final List<Comment> comments;

    public String name() { return name; }

    abstract void mutate(Node value);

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

    public record Comment(String value) {}

    public static final class Group extends Node {
        public final ArrayList<Node> children = new ArrayList<>();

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

    public static final class BoolCfg extends Node {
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

    public static final class IntCfg extends Node {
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

    public static final class DoubleCfg extends Node {
        public double value = 0;

        public DoubleCfg(String name, List<Comment> comments) {
            super(name, comments);
        }

        @Override
        public String toString() {
            return super.toString() + "\nDoubleCfg[" + name + "]=" + value;
        }

        @Override
        public void mutate(Node node) {
            if (!(node instanceof DoubleCfg cfg))
                throw new IllegalArgumentException("Cannot set double config to non-double-config!");
            value = cfg.value;
        }
    }

    public static final class StrCfg extends Node {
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

    public static final class StrListCfg extends Node {
        public final ArrayList<String> value;
        public Mutation mut = null;

        public StrListCfg(String name, List<Comment> comments, ArrayList<String> value) {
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

    public static final class IntListCfg extends Node {
        public final ArrayList<Integer> value;
        public Mutation mut = null;

        public IntListCfg(String name, List<Comment> comments, ArrayList<Integer> value) {
            super(name, comments);
            this.value = value;
        }

        @Override
        public String toString() {
            var builder = new StringBuilder(super.toString());
            builder.append("\nIntListCfg[").append(mut == null ? "" : mut.charr).append("|").append(name).append("]={");
            for (var s : value) {
                builder.append("\n\t").append(s).append(",");
            }
            builder.deleteCharAt(builder.length() - 1);
            builder.append("\n}");
            return builder.toString();
        }

        @Override
        public void mutate(Node node) {
            if (!(node instanceof IntListCfg cfg))
                throw new IllegalArgumentException("Cannot set string list config to non-string-list-config!");
            switch (cfg.mut) {
                case APPEND -> value.addAll(cfg.value);
                case SUBTRACT -> value.removeAll(cfg.value);
                default -> { value.clear(); value.addAll(cfg.value); }
            }
        }
    }

}
