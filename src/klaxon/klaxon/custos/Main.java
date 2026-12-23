package klaxon.klaxon.custos;

import java.io.IOException;
import java.net.URI;
import java.net.URL;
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

        checkMainPackage(config);
    }

    private static void checkMainPackage(Config config) {
        final var mainURL = config.basePackage;
        final var truncHash = config.baseHash.substring(0, 16);
        final var name = truncHash + "-" + Path.of(mainURL.getPath()).getFileName();
        final var mainPath = Path.of(".custos", name);

        // Check if the file exists and the hash validates
    }
}
