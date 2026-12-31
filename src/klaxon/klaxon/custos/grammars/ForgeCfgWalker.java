package klaxon.klaxon.custos.grammars;

import static java.util.stream.Collectors.toCollection;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import java.util.regex.Pattern;
import klaxon.klaxon.custos.grammars.forgecfg.ForgeCfgBaseListener;
import klaxon.klaxon.custos.grammars.forgecfg.ForgeCfgParser;
import klaxon.klaxon.custos.mutate.tree.Node;
import org.antlr.v4.runtime.Parser;

/// Walks a ForgeCfg tree and produces a Universal Config Tree (TM).
public class ForgeCfgWalker extends ForgeCfgBaseListener implements UCTBuilder {
    private final Stack<Node.Group> activeGroup = new Stack<>();
    private final Node.Group result;
    private boolean finished = false;

    // Comments are accumulated and then dropped onto whatever piece follows.
    private ArrayList<Node.Comment> comments = new ArrayList<>();
    private List<Node.Comment> drainComments() {
        var drain = comments;
        comments = new ArrayList<>();
        return drain;
    }

    public ForgeCfgWalker(Node.Group rootNode) {
        result = rootNode;
    }

    @Override
    public void accept(Parser parser) {
        parser.addParseListener(this);
        finished = false;
    }

    @Override
    public Node.Group getResult() {
        if (!finished) throw new IllegalStateException("Haven't parsed yet!");
        return result;
    }

    @Override
    public void enterFile(ForgeCfgParser.FileContext ctx) {
        if (finished) throw new IllegalStateException("Already parsed a tree!");
        activeGroup.push(result);
    }

    @Override
    public void exitFile(ForgeCfgParser.FileContext ctx) {
        finished = true;
    }

    @Override
    public void exitComments(ForgeCfgParser.CommentsContext ctx) {
        for (var comment : ctx.COMMENT()) {
            var text = comment.getText()
                    // Trim leading space, up to and including the comment character '#' and a space, if present
                    .replaceAll("(?<=\\n|^)\\s*?# ?", "")
                    .stripTrailing();
            comments.add(new Node.Comment(text));
        }
    }

    @Override
    public void enterGroupContent(ForgeCfgParser.GroupContentContext ctx) {
        var groupName = unescape(((ForgeCfgParser.GroupContext) ctx.getParent()).id().getText());
        activeGroup.peek().mutate(List.of(), new Node.Group(groupName, drainComments()));
        // We redo the lookup to avoid overwriting the tree, if it doesn't take the mutation.
        activeGroup.push((Node.Group) activeGroup.peek().get(groupName));
    }

    @Override
    public void exitGroup(ForgeCfgParser.GroupContext ctx) {
        activeGroup.pop();
    }

    @Override
    public void exitBoolCfg(ForgeCfgParser.BoolCfgContext ctx) {
        var cfg = new Node.BoolCfg(unescape(ctx.id().getText()), drainComments());
        cfg.value = Boolean.parseBoolean(ctx.BOOL().toString().substring(1));
        activeGroup.peek().mutate(List.of(), cfg);
    }

    @Override
    public void exitIntCfg(ForgeCfgParser.IntCfgContext ctx) {
        var cfg = new Node.IntCfg(unescape(ctx.id().getText()), drainComments());
        cfg.value = Integer.parseInt(ctx.INT().toString().substring(1));
        activeGroup.peek().mutate(List.of(), cfg);
    }

    @Override
    public void exitDoubleCfg(ForgeCfgParser.DoubleCfgContext ctx) {
        var cfg = new Node.DoubleCfg(unescape(ctx.id().getText()), drainComments());
        cfg.value = Double.parseDouble(ctx.doubleValue().getText().substring(1));
        activeGroup.peek().mutate(List.of(), cfg);
    }

    @Override
    public void exitStrCfg(ForgeCfgParser.StrCfgContext ctx) {
        var cfg = new Node.StrCfg(unescape(ctx.id().getText()), drainComments());
        var rawVal = ctx.strValue();
        cfg.value = rawVal.EMPTY() != null ? "" : rawVal.getText().substring(1);
        activeGroup.peek().mutate(List.of(), cfg);
    }

    @Override
    public void exitIntListCfg(ForgeCfgParser.IntListCfgContext ctx) {
        var cfgName = unescape(ctx.id().getText());
        var value = ctx.STRLS().getText();

        // Trim  < and >
        value = value
                .replaceFirst("\\s*<\\s*", "")
                .stripTrailing(); // catch whitespace after the >
        value = value.substring(0, value.length() - 1).stripTrailing(); // and before the >

        // Extract ints from the block
        var cfgValue = value.lines()
                .map(String::strip)
                .map(Integer::parseInt)
                .collect(toCollection(ArrayList::new));
        var cfg = new Node.IntListCfg(cfgName, drainComments(), cfgValue);

        var mut = ctx.mutator();
        cfg.mut = mut == null ? null : Node.Mutation.fromChar(mut.start.getText());
        activeGroup.peek().mutate(List.of(), cfg);
    }

    @Override
    public void exitStrListCfg(ForgeCfgParser.StrListCfgContext ctx) {
        var cfgName = unescape(ctx.id().getText());
        var value = ctx.STRLS().getText();

        // Trim  < and >
        value = value
                .replaceFirst("\\s*<\\s*", "")
                .stripTrailing(); // catch whitespace after the >
        value = value.substring(0, value.length() - 1).stripTrailing(); // and before the >

        // Extract strings from the block
        var cfgValue = value.lines()
                .map(String::strip)
                .map(ForgeCfgWalker::unescape)
                .collect(toCollection(ArrayList::new));
        var cfg = new Node.StrListCfg(cfgName, drainComments(), cfgValue);

        var mut = ctx.mutator();
        cfg.mut = mut == null ? null : Node.Mutation.fromChar(mut.start.getText());
        activeGroup.peek().mutate(List.of(), cfg);
    }

    private static String unescape(String id) {
        if (!id.startsWith("\"") || !id.endsWith("\"")) return id;
        id = id.substring(1, id.length() - 1);
        return id.replaceAll("\\\\([\\\\\"])", "$1");
    }
}
