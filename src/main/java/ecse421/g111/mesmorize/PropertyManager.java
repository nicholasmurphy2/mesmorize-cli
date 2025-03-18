package ecse421.g111.mesmorize;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class PropertyManager {

    private Properties properties;

    public PropertyManager() {
        InputStream s = App.class.getClassLoader().getResourceAsStream("app.properties");
        if (s == null) {
            throw new RuntimeException("unable to load app.properties");
        }

        Properties p = new Properties();
        try {
            p.load(s);
            this.properties = p;
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("unable to load resources");
        }
    }

    public String getProperty(String key) {
        return this.properties.getProperty(key);
    }
}
