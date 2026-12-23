package klaxon.klaxon.custos;


import static java.nio.file.StandardOpenOption.READ;
import static java.util.Objects.requireNonNull;
import static klaxon.klaxon.custos.Config.Keys.BASE_FORMAT;
import static klaxon.klaxon.custos.Config.Keys.BASE_HASH;
import static klaxon.klaxon.custos.Config.Keys.SERVER_LOCATION;
import static klaxon.klaxon.custos.Config.Keys.SERVER_NAME;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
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

    final String serverName;
    final String serverLocation;
    final URI basePackage;
    final String baseFormat;
    final String baseHash;

    public Config(Properties props) {
        this.serverName = props.getProperty(SERVER_NAME.value);
        this.serverLocation = props.getProperty(SERVER_LOCATION.value);

        this.basePackage = URI.create(requireNonNull(props.getProperty(Keys.BASE_PACKAGE.value)));
        this.baseFormat = requireNonNull(props.getProperty(BASE_FORMAT.value));
        this.baseHash = requireNonNull(props.getProperty(BASE_HASH.value));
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
