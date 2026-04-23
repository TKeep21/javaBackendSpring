package app.io.autoconfigure;

import app.io.ConsoleIoService;
import app.io.IoService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@EnableConfigurationProperties(IoServiceProperties.class)
public class IoServiceAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(IoService.class)
    public IoService ioService(IoServiceProperties properties) {
        return new ConsoleIoService(properties.isReturnNullOnEof());
    }
}
