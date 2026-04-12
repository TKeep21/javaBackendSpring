package config;

import converter.UserConverter;
import io.ConsoleIoService;
import io.IoService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportResource;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.convert.ConversionService;

@Configuration
@ComponentScan(basePackages = {"operation", "app", "greeting", "converter", "calculation"})
@PropertySource("classpath:application.properties")
@ImportResource("classpath:application-context.xml")
public class AppConfig {

    @Bean
    public IoService ioService() {
        return new ConsoleIoService();
    }

    @Bean
    public ConversionService conversionService(UserConverter userConverter) {
        org.springframework.core.convert.support.DefaultConversionService service =
                new org.springframework.core.convert.support.DefaultConversionService();

        service.addConverter(userConverter);

        return service;
    }

    @Bean
    public static org.springframework.context.support.PropertySourcesPlaceholderConfigurer propertyConfigurer() {
        return new org.springframework.context.support.PropertySourcesPlaceholderConfigurer();
    }
}
