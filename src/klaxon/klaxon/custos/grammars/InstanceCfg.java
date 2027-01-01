package klaxon.klaxon.custos.grammars;

import static java.util.stream.Collectors.toMap;
import static org.antlr.v4.runtime.CharStreams.fromString;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.stream.Collectors;
import klaxon.klaxon.custos.mutate.tree.Node;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Lexer;

public class InstanceCfg extends Grammar {
    @Override
    public String parseUCT(String base, String mutation) {
        // PolyMC's instance.cfg is an extremely simple format, we can just parse it as a hashmap
        var cfg = new LinkedHashMap<String, String>();
        base.lines().forEach(s -> {
            var kv = s.split("=", 2);
            cfg.put(kv[0], kv[1]);
        });
        mutation.lines().forEach(s -> {
            var kv = s.split("=", 2);
            cfg.put(kv[0], kv[1]);
        });

        return cfg.sequencedEntrySet()
                .stream()
                .map(e -> e.getKey() + "=" + e.getValue() + "\n")
                .collect(Collectors.joining());
    }

    @Override Lexer getLexer(CharStream chars) { return null; }
    @Override FileParser getParser(CommonTokenStream tokens) { return null; }
    @Override UCTBuilder getWalker(Node.Group root) { return null; }
    @Override BaseDumper getDumper() { return null; }
}
