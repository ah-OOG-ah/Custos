package klaxon.klaxon.custos.grammars;

import klaxon.klaxon.custos.mutate.tree.Node;

public class SUTxtDumper extends BaseDumper {
    @Override
    public String dumpNode(Node node) {
        var builder = new StringBuilder();
        if (node.comments.isEmpty())
            builder.append("\n");
        else
            for (var comment : node.comments)
                builder.append("\n\n// ").append(comment.value().replace("\n", "\n// "));

        var escapedName = node.name;
        switch (node) {
            case Node.Group group -> {
                builder.append("\n\n[").append(escapedName).append("]");
                for (var child : group.children) {
                    builder.append(dumpNode(child));
                }
            }
            case Node.StrCfg strCfg ->
                    builder.append("\n").append(escapedName).append(": ").append(strCfg.value);
            default -> throw new UnsupportedOperationException("SUTxt doesn't support " + node.getClass().getName() + " configs");
        }

        return builder.toString();
    }
}
