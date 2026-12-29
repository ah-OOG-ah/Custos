package klaxon.klaxon.custos.mutate;

import java.util.ArrayList;
import java.util.List;

/// A Universal Config Tree is a generalized tree, capable of representing any configuration file... in theory.
/// In practice? We'll see.
public class UCT {
    public List<Node> children = new ArrayList<>();

    public interface Node {}
    public static class Group implements Node {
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
    }

    public static class BoolCfg implements Node {
        public final String name;
        public boolean value = false;

        public BoolCfg(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "\nBoolCfg[" + name + "]=" + value;
        }
    }

    public static class IntCfg implements Node {
        public final String name;
        public int value = 0;

        public IntCfg(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "\nIntCfg[" + name + "]=" + value;
        }
    }

    public static class StrCfg implements Node {
        public final String name;
        public String value = "";

        public StrCfg(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "\nStrCfg[" + name + "]=" + value;
        }
    }

    public static class StrListCfg implements Node {
        public final String name;
        public List<String> value = new ArrayList<>();
        public Mutation mut = null;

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

    @Override
    public String toString() {
        var builder = new StringBuilder();
        builder.append("Root {");
        for (var n : children) {
            builder.append(n.toString().replace("\n", "\n\t"));
        }
        builder.append("\n}");
        return builder.toString();
    }
}
