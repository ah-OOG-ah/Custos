package klaxon.klaxon.custos.grammars;

import java.util.regex.Pattern;
import klaxon.klaxon.custos.mutate.tree.Node;

public class ForgeCfgDumper {
    /// Same as {@link #asForgeCfg(Node)} but it skips the given node. Otherwise, you get a Root dump. Oops.
    public static String dumpChildren(Node.Group node) {
        var builder = new StringBuilder();
        for (var child : node.children)
            builder.append(asForgeCfg(child));
        return builder.toString().stripLeading();
    }

    /// Dump a UCT into Forge config format. Yipee.
    public static String asForgeCfg(Node node) {
        var builder = new StringBuilder();
        if (node.comments.isEmpty())
            builder.append("\n");
        else
            for (var comment : node.comments)
                builder.append("\n\n# ").append(comment.value().replace("\n", "\n# "));

        var escapedName = escapeString(node.name);
        switch (node) {
            case Node.Group group -> {
                builder.append("\n").append(escapedName).append(" {");
                for (var child : group.children) {
                    builder.append(asForgeCfg(child).replace("\n", "\n\t"));
                }
                builder.append("\n}");
            }
            case Node.BoolCfg boolCfg ->
                    builder.append("\nB:").append(escapedName).append(boolCfg.value ? "=true" : "=false");
            case Node.IntCfg intCfg ->
                    builder.append("\nI:").append(escapedName).append("=").append(intCfg.value);
            case Node.DoubleCfg doubleCfg ->
                    builder.append("\nI:").append(escapedName).append("=").append(doubleCfg.value);
            case Node.StrCfg strCfg ->
                    builder.append("\nS:").append(escapedName).append("=").append(strCfg.value);
            case Node.StrListCfg strListCfg -> {
                builder.append("\nS:").append(escapedName).append(" <");
                for (var string : strListCfg.value) {
                    builder.append("\n\t").append(escapeString(string));
                }
                builder.append("\n >");
            }
            case Node.IntListCfg intListCfg -> {
                builder.append("\nS:").append(escapedName).append(" <");
                for (var num : intListCfg.value) {
                    builder.append("\n\t").append(num);
                }
                builder.append("\n >");
            }
        }

        return builder.toString();
    }

    private static final Pattern NO_SPECIAL_CHARS = Pattern.compile("[^\\\\\"{},()\\s]+");
    private static final Pattern ESCAPED_CHARS = Pattern.compile("[\\\\\"]");
    private static String escapeString(String identifier) {
        if (NO_SPECIAL_CHARS.matcher(identifier).matches())
            return identifier;
        return '"' + ESCAPED_CHARS.matcher(identifier).replaceAll("\\$0") + '"';
    }
}
