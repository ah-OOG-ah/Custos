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
import java.util.zip.ZipFile;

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

        final var basePath = checkBasePackage(config);
        deleteUnignoredFiles(serverPath);
        installBasePackage(basePath, serverPath);
    }

    /// Install files from the base package, overwriting ignored files if present
    private static void installBasePackage(Path mainPath, Path serverPath) {
        IO.println("Installing base package...");
        try (final var basePackage = new ZipFile(mainPath.toFile())) {
            final var entries = basePackage.entries().asIterator();
            while (entries.hasNext()) {
                final var entry = entries.next();
                final var entryPath = serverPath.resolve(entry.getName());
                if (entry.isDirectory()) Files.createDirectories(entryPath);
                else {
                    Files.createDirectories(entryPath.getParent());
                    Files.write(
                            entryPath,
                            basePackage.getInputStream(entry).readAllBytes());
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static void deleteUnignoredFiles(Path serverPath) {
        IO.println("Clearing old files...");

        final var ignore = new Ignore(Path.of(".custosignore"));
        try {
            Files.walkFileTree(serverPath, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                    final var relPath = serverPath.relativize(dir);
                    if (ignore.ignored(relPath)) return FileVisitResult.SKIP_SUBTREE;

                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                    final var relPath = serverPath.relativize(file);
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

    /// Checks if the base package exists and matches the checksum. If not, downloads it.
    /// @return Path to the main package.
    private static Path checkBasePackage(Config config) {
        final var baseURL = config.basePackage;
        final var name = config.baseHash.truncated() + "-" + Path.of(baseURL.getPath()).getFileName();
        final var basePath = Path.of(".custos", name);

        // Check if the file exists and the hash validates
        if (!basePath.toFile().isFile()) {
            IO.println("Downloading base package");
            try {
                var dl = Channels.newChannel(baseURL.openStream());
                Files.createDirectories(Path.of(".custos"));
                try (var os = new FileOutputStream(basePath.toFile())) {
                    os.getChannel().transferFrom(dl, 0, Long.MAX_VALUE);
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            IO.println("Download complete.");
        }

        // Check if the hash matches
        if (!config.baseHash.fileMatches(basePath)) {
            throw new RuntimeException("base package mismatch!");
        } else {
            IO.println("Base package hash match");
        }

        return basePath;
    }
}
