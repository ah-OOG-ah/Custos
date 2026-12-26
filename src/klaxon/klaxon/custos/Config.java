package klaxon.klaxon.custos;


import static java.nio.file.StandardOpenOption.READ;
import static java.util.Objects.requireNonNull;
import static klaxon.klaxon.custos.Config.Keys.BASE_FORMAT;
import static klaxon.klaxon.custos.Config.Keys.BASE_HASH;
import static klaxon.klaxon.custos.Config.Keys.SERVER_LOCATION;
import static klaxon.klaxon.custos.Config.Keys.SERVER_NAME;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Objects;
import java.util.Properties;

public class Config {
    private static final Properties DEFAULTS = new Properties();
    static {
        DEFAULTS.setProperty(SERVER_NAME.value, "MC Server #?");
        DEFAULTS.setProperty(SERVER_LOCATION.value, "mcserver");
    }

    enum Keys {
        SERVER_NAME("serverName"),
        SERVER_LOCATION("serverLocation"),

        BASE_PACKAGE("basePackage"),
        BASE_FORMAT("basePackage.format"),
        BASE_HASH("basePackage.hash");

        final String value;

        Keys(String value) {
            this.value = value;
        }
    }

    public static class Hash {
        private final String value;

        public Hash(String hash) {
            if (!hash.startsWith("sha256:")) throw new IllegalArgumentException();
            value = hash.split(":")[1];
        }

        public String truncated() {
            return "sha256:" + value.substring(0, 8);
        }

        public boolean fileMatches(Path path) {
            MessageDigest digest;
            try {
                digest = MessageDigest.getInstance("sha256");
            } catch (NoSuchAlgorithmException e) {
                // should be unreachable
                throw new RuntimeException(e);
            }

            try (var is = Files.newInputStream(path)) {
                var dis = new DigestInputStream(is, digest);
                dis.readAllBytes();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            return Objects.equals(
                    HexFormat.of().formatHex(digest.digest()),
                    value);
        }
    }

    final String serverName;
    final String serverLocation;
    final URL basePackage;
    final String baseFormat;
    final Hash baseHash;

    public Config(Properties props) {
        this.serverName = props.getProperty(SERVER_NAME.value);
        this.serverLocation = props.getProperty(SERVER_LOCATION.value);

        this.basePackage = parseURL(props.getProperty(Keys.BASE_PACKAGE.value));
        this.baseFormat = requireNonNull(props.getProperty(BASE_FORMAT.value));
        this.baseHash = new Hash(requireNonNull(props.getProperty(BASE_HASH.value)));
    }

    private static URL parseURL(String str) {
        Objects.requireNonNull(str);
        final var uri = URI.create(str);
        try {
            if (uri.isAbsolute()) {
                return uri.toURL();
            }

            // Resolve relative paths against the current working directory.
            return Path.of(".").toUri().resolve(uri).toURL();
        } catch (MalformedURLException e) {
            throw new RuntimeException(e);
        }
    }

    static Config load(Path location) {
        final var props = new Properties(DEFAULTS);
        try {
            props.load(Files.newInputStream(location, READ));
        } catch (IOException e) {
            IO.println("[WARN] Failed to load config from " + location);
            IO.println("[WARN] Falling back to defaults. Exception printed below:");
            //noinspection CallToPrintStackTrace
            e.printStackTrace();
        }

        return new Config(props);
    }
}
