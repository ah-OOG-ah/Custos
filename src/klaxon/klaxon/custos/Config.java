package klaxon.klaxon.custos;


import static java.nio.file.StandardOpenOption.READ;
import static klaxon.klaxon.custos.Config.Keys.SERVER_NAME;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class Config {
    private static final Properties DEFAULTS = new Properties();
    static {
        DEFAULTS.setProperty(SERVER_NAME.value, "MC Server #?");
    }

    enum Keys {
        SERVER_NAME("serverName");

        final String value;

        Keys(String value) {
            this.value = value;
        }
    }

    final String serverName;

    public Config(Properties props) {
        this.serverName = props.getProperty(SERVER_NAME.value);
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
