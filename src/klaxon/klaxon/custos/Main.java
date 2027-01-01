package klaxon.klaxon.custos;

import static klaxon.klaxon.custos.Names.MUTATION_SFX;
import static klaxon.klaxon.custos.Names.REMOVE_FILE;
import static klaxon.klaxon.custos.Names.RESERVED_NAMES;
import static klaxon.klaxon.custos.Names.trimSfx;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.channels.Channels;
import java.nio.file.DirectoryNotEmptyException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.HashSet;
import java.util.Set;
import java.util.zip.ZipFile;
import klaxon.klaxon.custos.cfg.Config;
import klaxon.klaxon.custos.cfg.Package;
import klaxon.klaxon.custos.mutate.Mutations;
import org.apache.commons.io.FileUtils;

public class Main {
    static void main() {
        final var config = Config.load(Path.of("./custos.properties"));

        // Check for server directory
        var serverPath = Path.of(config.serverLocation);
        if (!Files.isDirectory(serverPath)) {
            try {
                Files.createDirectory(serverPath);
            } catch (IOException e) {
                IO.println("[WARN] Failed to create install directory!");
                throw new RuntimeException(e);
            }
        }

        final var basePath = dlAndCheckPackage(config.base);
        final var ignore = deleteUnignoredFiles(serverPath);

        IO.println("Installing base package...");
        installPackage(basePath, serverPath, config.base.format(), ignore);

        // Apply each overlay in order.
        for (var overlay : config.overlays) {
            IO.println("Applying overlay " + overlay.name());
            var path = dlAndCheckPackage(overlay);
            installPackage(path, serverPath, overlay.format(), ignore);
        }

        IO.println("Finished installation!");
    }

    private static Ignore deleteUnignoredFiles(Path serverPath) {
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

        return ignore;
    }

    private static Path dlAndCheckPackage(Package package_) {
        final var source = package_.location();
        final var filename = package_.hash().truncated() + "-" + Path.of(source.getPath()).getFileName();
        final var path = Path.of(".custos", filename);

        // Check if the file exists and the hash validates
        if (!path.toFile().isFile()) {
            IO.println("Downloading package " + package_.name());
            try {
                var dl = Channels.newChannel(source.openStream());
                Files.createDirectories(Path.of(".custos"));
                try (var os = new FileOutputStream(path.toFile())) {
                    os.getChannel().transferFrom(dl, 0, Long.MAX_VALUE);
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            IO.println("Download complete.");
        }

        // Check if the hash matches
        if (!package_.hash().fileMatches(path)) throw new RuntimeException("Hash mismatch!");

        return path;
    }

    private static void installPackage(Path path, Path targetDirectory, Package.Format format, Ignore ignore) {
        try (final var packageZip = new ZipFile(path.toFile())) {
            final var archive = new Package.Archive(format, packageZip);

            final var custosRemove = archive.getEntry(REMOVE_FILE);
            final Set<String> removed;
            if (custosRemove != null) {
                final var lines = new InputStreamReader(packageZip.getInputStream(custosRemove))
                        .readAllLines().stream()
                        .filter(s -> !s.isBlank())
                        .toList();
                for (var line : lines) {
                    final var removePath = targetDirectory.resolve(line);
                    try {
                        FileUtils.forceDelete(removePath.toFile());
                    } catch (FileNotFoundException ignored) {}
                }
                removed = Set.copyOf(lines);
            } else {
                removed = Set.of();
            }

            final var entrySet = new HashSet<String>();
            packageZip.entries().asIterator().forEachRemaining(e -> entrySet.add(e.getName()));

            final var entries = packageZip.entries().asIterator();
            while (entries.hasNext()) {
                final var entry = entries.next();
                final var name = archive.getName(entry);

                // Don't unpack reserved file names. They're not intended to actually be installed!
                if (RESERVED_NAMES.contains(name)) continue;
                else if (removed.contains(name))
                    throw new IllegalArgumentException("Package attempted to include a file it deletes!");
                else if (name.endsWith(MUTATION_SFX)) {
                    var nameSansCustos = trimSfx(name, MUTATION_SFX);
                    if (removed.contains(nameSansCustos))
                        throw new IllegalArgumentException("Package attempted to mutate a file it deletes!");

                    // Check if the mutation is legal
                    if (entrySet.contains(nameSansCustos))
                        throw new IllegalArgumentException("Package attempted to include a file it mutates!");

                    // Check if we can apply the mutation
                    var mutation = Mutations.fromExtension(nameSansCustos);
                    if (mutation == null) throw new UnsupportedOperationException("No mutation available for " + name);

                    var basePath = targetDirectory.resolve(nameSansCustos);
                    var baseText = Files.readString(basePath);
                    var mutationText = new InputStreamReader(packageZip.getInputStream(entry)).readAllAsString();
                    var mutatedText = mutation.grammar.parseUCT(baseText, mutationText);
                    Files.writeString(basePath, mutatedText);

                    continue;
                }

                final var entryPath = targetDirectory.resolve(name);
                // This is an overwrite; only proceed if the file is NOT ignored
                if (ignore.ignored(Path.of(name))) continue;

                if (entry.isDirectory()) Files.createDirectories(entryPath);
                else {
                    Files.createDirectories(entryPath.getParent());
                    Files.write(
                            entryPath,
                            packageZip.getInputStream(entry).readAllBytes());
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
