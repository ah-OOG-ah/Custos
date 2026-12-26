package klaxon.klaxon.custos.cfg;

import java.net.URL;
import java.util.Objects;

public record Package(String name, URL location, String format, Config.Hash hash) implements Comparable<Package> {
    public Package {
        Objects.requireNonNull(location);
        Objects.requireNonNull(format);
        Objects.requireNonNull(hash);
    }

    @Override
    public int compareTo(Package o) {
        return name.compareTo(o.name);
    }
}
