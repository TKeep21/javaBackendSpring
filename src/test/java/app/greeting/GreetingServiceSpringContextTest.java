package app.greeting;

import app.localization.LocalizationService;
import app.user.Form;
import app.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SpringJUnitConfig
@ContextConfiguration(classes = GreetingServiceSpringContextTest.TestConfig.class)
class GreetingServiceSpringContextTest {

    @Autowired
    private GreetingService greetingService;

    @Autowired
    private LocalizationService localizationService;

    @Test
    void shouldUseLocalizationServiceInPureSpringContext() {
        when(localizationService.getMessage("greeting.message", "milord", "John"))
                .thenReturn("Hello, milord John");

        assertEquals("Hello, milord John", greetingService.greet());
    }

    @Configuration(proxyBeanMethods = false)
    static class TestConfig {

        @Bean
        User user() {
            return new User("John", Form.MILORD);
        }

        @Bean
        LocalizationService localizationService() {
            return mock(LocalizationService.class);
        }

        @Bean
        GreetingService greetingService(User user, LocalizationService localizationService) {
            return new GreetingService(user, localizationService);
        }
    }
}
