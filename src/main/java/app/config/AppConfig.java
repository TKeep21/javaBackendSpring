package app.config;

import app.converter.UserConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.ConversionService;
import org.springframework.core.convert.support.DefaultConversionService;

@Configuration
public class AppConfig {

    @Bean
    public ConversionService conversionService(UserConverter userConverter) {
        DefaultConversionService service = new DefaultConversionService();
        service.addConverter(userConverter);
        return service;
    }
}
