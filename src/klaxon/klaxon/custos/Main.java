package klaxon.klaxon.custos;

import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.Channels;
import java.nio.file.DirectoryNotEmptyException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;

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

        // Main package is valid, move to installation.
        // Delete anything that's not in the whitelist.
        final var ignore = new Ignore(Path.of(".custosignore"));
        try {
            Files.walkFileTree(serverPath, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                    final var relPath = serverPath.relativize(dir);
                    IO.println("pre visit " + dir + " at " + relPath);
                    if (ignore.ignored(relPath)) return FileVisitResult.SKIP_SUBTREE;

                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                    final var relPath = serverPath.relativize(file);
                    IO.println("visit " + file + " at " + relPath);
                    if (ignore.ignored(relPath)) return FileVisitResult.CONTINUE;

                    // The file is *not* ignored, delete it
                    Files.delete(file);
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                    // never deleted
                    if (serverPath.equals(dir)) return FileVisitResult.CONTINUE;

                    final var relPath = serverPath.relativize(dir);
                    IO.println("post visit " + dir + " at " + relPath);
                    if (ignore.ignored(relPath)) return FileVisitResult.CONTINUE;

                    // If not ignored, and if empty, delete it
                    try {
                        Files.delete(dir);
                        // Yes, swallowing exceptions is ugly. However, I don't know of a better way to avoid TOCTOU.
                    } catch (DirectoryNotEmptyException ignored) {}

                    return super.postVisitDirectory(dir, exc);
                }
            });
        } catch (IOException e) {
            IO.println("[FATAL] Failed to clean old files!");
            throw new RuntimeException(e);
        }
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
                Files.createDirectories(Path.of(".custos"));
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
