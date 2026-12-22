package klaxon.klaxon.custos;

import java.nio.file.Path;

public class Main {
    static void main() {
        final var config = Config.load(Path.of("./custos.properties"));

    }
}
