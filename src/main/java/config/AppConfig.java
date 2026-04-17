package config;

import converter.UserConverter;
import io.DeprecatedIoService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.ImportResource;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.convert.ConversionService;

@Configuration
@EnableAspectJAutoProxy
@ComponentScan(basePackages = {"operation", "app", "greeting", "converter", "calculation", "logging", "io"})
@PropertySource("classpath:application.properties")
@ImportResource("classpath:application-context.xml")
public class AppConfig {

    @Bean(name = "ioService")
    @Primary
    public DeprecatedIoService ioService() {
        return new DeprecatedIoService();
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
