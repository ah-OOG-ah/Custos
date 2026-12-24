package klaxon.klaxon.custos;

import static java.nio.file.Files.newOutputStream;

import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.nio.channels.Channels;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HexFormat;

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
        final var name = config.baseHash.truncated() + "-" + Path.of(mainURL.getPath()).getFileName();
        final var mainPath = Path.of(".custos", name);

        // Check if the file exists and the hash validates
        if (!mainPath.toFile().isFile()) {
            IO.println("Downloading main package");
            try {
                var dl = Channels.newChannel(mainURL.openStream());
                try (var os = new FileOutputStream(mainPath.toFile())) {
                    os.getChannel().transferFrom(dl, 0, Long.MAX_VALUE);
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            IO.println("Download complete.");
        }

        // Check if the hash matches
        if (!config.baseHash.fileMatches(mainPath)) {
            throw new RuntimeException("main package mismatch!");
        } else {
            IO.println("Main package hash match");
        }
    }
}
