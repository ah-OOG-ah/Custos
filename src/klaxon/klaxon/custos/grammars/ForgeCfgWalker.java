package klaxon.klaxon.custos.grammars;

import static java.util.stream.Collectors.toCollection;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import java.util.regex.Pattern;
import klaxon.klaxon.custos.grammars.forgecfg.ForgeCfgBaseListener;
import klaxon.klaxon.custos.grammars.forgecfg.ForgeCfgParser;
import klaxon.klaxon.custos.mutate.UCT;
import klaxon.klaxon.custos.mutate.tree.Node;

/// Walks a ForgeCfg tree and produces a UCT.
public class ForgeCfgWalker extends ForgeCfgBaseListener {
    private final Stack<Node.Group> activeGroup = new Stack<>();
    private final Node.Group result;
    private boolean finished = false;

    public ForgeCfgWalker(Node.Group rootNode) {
        result = rootNode;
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
    public void enterGroup(ForgeCfgParser.GroupContext ctx) {
        var groupName = unescape(ctx.start.getText());
        activeGroup.peek().mutate(List.of(), new Node.Group(groupName));
        activeGroup.push((Node.Group) activeGroup.peek().get(groupName));
    }

    @Override
    public void exitGroup(ForgeCfgParser.GroupContext ctx) {
        activeGroup.pop();
    }

    @Override
    public void exitBoolCfg(ForgeCfgParser.BoolCfgContext ctx) {
        var cfg = new UCT.BoolCfg(ctx.ID().getText());
        cfg.value = Boolean.parseBoolean(ctx.BOOL().toString().substring(1));
        activeGroup.peek().mutate(List.of(), cfg);
    }

    @Override
    public void exitIntCfg(ForgeCfgParser.IntCfgContext ctx) {
        var cfg = new UCT.IntCfg(ctx.ID().getText());
        cfg.value = Integer.parseInt(ctx.INT().toString().substring(1));
        activeGroup.peek().mutate(List.of(), cfg);
    }

    @Override
    public void exitStrCfg(ForgeCfgParser.StrCfgContext ctx) {
        var cfg = new UCT.StrCfg(ctx.ID().getText());
        var value = ctx.INT() != null ? ctx.INT() : ctx.STR();
        cfg.value = value.toString().substring(1);
        activeGroup.peek().mutate(List.of(), cfg);
    }

    private static final Pattern STRING_TOKEN = Pattern.compile("\"(?<etext>(\\\\|\"|.)*?)\"|(?<rtext>[^,\\s]+)");

    @Override
    public void exitStrListCfg(ForgeCfgParser.StrListCfgContext ctx) {
        var cfgName = ctx.ID().getText();
        var value = ctx.STRLS().getText();

        // Trim ={ and }
        value = value
                .replaceFirst("=\\s*\\{", "")
                .stripTrailing();
        value = value.substring(0, value.length() - 1);

        // Split list into tokens;
        var cfgValue = STRING_TOKEN.matcher(value).results().map(mr -> {
            var etext = mr.group("etext");
            return etext == null
                    ? mr.group("rtext")
                    : unescape(etext);
        }).collect(toCollection(ArrayList::new));
        var cfg = new Node.StrListCfg(cfgName, cfgValue);

        var mut = ctx.mutator();
        cfg.mut = mut == null ? null : Node.Mutation.fromChar(mut.start.getText());
        activeGroup.peek().mutate(List.of(), cfg);
    }

    public Node.Group getResult() {
        if (!finished) throw new IllegalStateException("Haven't parsed yet!");
        return result;
    }

    private static String unescape(String id) {
        if (!id.startsWith("\"") || !id.endsWith("\"")) return id;
        id = id.substring(1, id.length() - 1);
        return id.replaceAll("\\\\([\\\\\"])", "$1");
    }
}
