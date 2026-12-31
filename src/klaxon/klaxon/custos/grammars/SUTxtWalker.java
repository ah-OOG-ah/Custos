package klaxon.klaxon.custos.grammars;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import java.util.stream.Collectors;
import klaxon.klaxon.custos.grammars.forgecfg.ForgeCfgParser;
import klaxon.klaxon.custos.grammars.sutxt.SUTxtBaseListener;
import klaxon.klaxon.custos.grammars.sutxt.SUTxtParser;
import klaxon.klaxon.custos.mutate.tree.Node;
import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;

public class SUTxtWalker extends SUTxtBaseListener implements UCTBuilder {
    private Node.Group activeGroup;
    private final Node.Group result;
    private boolean finished = false;

    public SUTxtWalker(Node.Group uct) {
        this.result = uct;
    }

    @Override
    public void accept(Parser parser) {
        parser.addParseListener(this);
        finished = false;
    }

    @Override
    public Node.Group getResult() {
        if (!finished) throw new IllegalStateException("unfinished parse!");
        return result;
    }

    private static ArrayList<Node.Comment> getComments(List<TerminalNode> comments) {
        return comments.stream()
                .map(ParseTree::getText)
                // Remove the leading "  // " sections
                .map(s -> s.replaceAll("(?<=\\n|^)\\s*?// ?", ""))
                .map(String::stripTrailing)
                .map(Node.Comment::new)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    @Override
    public void exitFile(SUTxtParser.FileContext ctx) {
        finished = true;
    }

    @Override
    public void exitGroupHeader(SUTxtParser.GroupHeaderContext ctx) {
        var rawName = ctx.HEADER().getText();
        var groupName = rawName.substring(1, rawName.length() - 1);
        result.mutate(List.of(), new Node.Group(groupName, getComments(ctx.COMMENT())));
        // We redo the lookup to avoid overwriting the tree, if it doesn't take the mutation.
        activeGroup = (Node.Group) result.get(groupName);
    }

    @Override
    public void exitProperty(SUTxtParser.PropertyContext ctx) {
        var cfg = new Node.StrCfg(ctx.KEY().getText(), getComments(ctx.COMMENT()));
        cfg.value = ctx.VALUE().getText().substring(2).strip();
        activeGroup.mutate(List.of(), cfg);
    }
}
