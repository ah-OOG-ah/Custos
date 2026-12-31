package klaxon.klaxon.custos.cfg;

import java.net.URL;
import java.util.Objects;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public record Package(String name, URL location, Format format, Config.Hash hash) implements Comparable<Package> {
    public Package {
        Objects.requireNonNull(location);
        Objects.requireNonNull(format);
        Objects.requireNonNull(hash);
    }

    @Override
    public int compareTo(Package o) {
        return name.compareTo(o.name);
    }

    public enum Format {
        /// Literally just the contents of a .minecraft folder zipped up.
        MINECRAFT,
        /// The archive PolyMC exports/imports.
        POLYMC;

        public static Format fromString(String string) {
            return switch (string) {
                case ".minecraft" -> MINECRAFT;
                case "polymc" -> POLYMC;
                default -> throw new IllegalArgumentException("No such format " + string + "!");
            };
        }
    }

    public record Archive(Format format, ZipFile backing) {
        private int rootDepth() {
            return switch (format) {
                case MINECRAFT -> 0;
                case POLYMC -> 1;
            };
        }

        private String trimRoot(String s) {
            for (int i = 0; i < rootDepth(); ++i) s = s.replaceFirst("[\\s\\S]*?/", "");
            return s;
        }

        public ZipEntry getEntry(String name) {
            return backing.getEntry(trimRoot(name));
        }

        public String getName(ZipEntry ze) {
            return trimRoot(ze.getName());
        }
    }
}
