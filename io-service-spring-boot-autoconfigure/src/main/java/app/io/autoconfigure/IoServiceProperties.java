package app.io.autoconfigure;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.io")
public class IoServiceProperties {

    private boolean returnNullOnEof = true;

    public boolean isReturnNullOnEof() {
        return returnNullOnEof;
    }

    public void setReturnNullOnEof(boolean returnNullOnEof) {
        this.returnNullOnEof = returnNullOnEof;
    }
}
