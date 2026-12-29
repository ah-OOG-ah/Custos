package klaxon.klaxon.custos.mutate.tree;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import klaxon.klaxon.custos.mutate.UCT;

public interface Node {
    String name();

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

    interface ParentNode extends Node {
        Node get(String key);
        Stream<Node> children();
    }

    class Group implements ParentNode {
        public final String name;
        public final List<Node> children = new ArrayList<>();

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

        @Override
        public Node get(String key) {
            return children.stream()
                    .filter(n -> Objects.equals(n.name(), key))
                    .findAny()
                    .orElse(null);
        }

        /// Returns a depth-first iterator over the children.
        @Override public Stream<Node> children() {
            return children.stream().flatMap(n -> {
                if (!(n instanceof ParentNode pn)) return Stream.of(n);
                return Stream.concat(Stream.of(pn), pn.children());
            });
        }

        @Override public String name() { return name; }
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
    }
}
