package klaxon.klaxon.custos;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    static void main() {
        final var config = Config.load(Path.of("./custos.properties"));

        // Check for server directory
        var serverPath = Path.of(config.serverLocation);
        if (!Files.isDirectory(serverPath)) {
            try {
                Files.createDirectory(serverPath);
            } catch (IOException e) {
                IO.println("[WARN] Failed to create server directory!");
                throw new RuntimeException(e);
            }
        }


    }
}
