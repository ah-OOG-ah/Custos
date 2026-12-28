package klaxon.klaxon.custos.grammars;

import java.util.List;
import java.util.Stack;
import klaxon.klaxon.custos.grammars.forgecfg.ForgeCfgBaseListener;
import klaxon.klaxon.custos.grammars.forgecfg.ForgeCfgParser;
import klaxon.klaxon.custos.mutate.UCT;

/// Walks a ForgeCfg tree and produces a UCT.
public class ForgeCfgWalker extends ForgeCfgBaseListener {
    private final Stack<List<UCT.Node>> activeGroup = new Stack<>();
    private final UCT result = new UCT();
    private boolean finished = false;

    @Override
    public void enterFile(ForgeCfgParser.FileContext ctx) {
        if (finished) throw new IllegalStateException("Already parsed a tree!");
        activeGroup.push(result.children);
    }

    @Override
    public void exitFile(ForgeCfgParser.FileContext ctx) {
        finished = true;
    }

    @Override
    public void enterGroup(ForgeCfgParser.GroupContext ctx) {
        var group = new UCT.Group(unescape(ctx.start.getText()));
        activeGroup.peek().add(group);
        activeGroup.push(group.children);
    }

    @Override
    public void exitGroup(ForgeCfgParser.GroupContext ctx) {
        activeGroup.pop();
    }

    @Override
    public void exitBoolCfg(ForgeCfgParser.BoolCfgContext ctx) {
        var cfg = new UCT.BoolCfg(ctx.ID().getText());
        cfg.value = Boolean.parseBoolean(ctx.BOOL().toString().substring(1));
        activeGroup.peek().add(cfg);
    }

    @Override
    public void exitIntCfg(ForgeCfgParser.IntCfgContext ctx) {
        var cfg = new UCT.IntCfg(ctx.ID().getText());
        cfg.value = Integer.parseInt(ctx.INT().toString().substring(1));
        activeGroup.peek().add(cfg);
    }

    @Override
    public void exitStrCfg(ForgeCfgParser.StrCfgContext ctx) {
        var cfg = new UCT.StrCfg(ctx.ID().getText());
        var value = ctx.INT() != null ? ctx.INT() : ctx.STR();
        cfg.value = value.toString().substring(1);
        activeGroup.peek().add(cfg);
    }

    public UCT getResult() {
        if (!finished) throw new IllegalStateException("Haven't parsed yet!");
        return result;
    }

    private static String unescape(String id) {
        if (!id.startsWith("\"") || !id.endsWith("\"")) return id;
        id = id.substring(1, id.length() - 1);
        return id.replaceAll("\\\\([\\\\\"])", "$1");
    }
}
