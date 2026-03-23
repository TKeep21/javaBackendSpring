package config;

import io.ConsoleIoService;
import io.IoService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportResource;

@Configuration
@ComponentScan(basePackages = {"operation", "app"})
@ImportResource("classpath:application-context.xml")
public class AppConfig {

    @Bean
    public IoService ioService() {
        return new ConsoleIoService();
    }
}
