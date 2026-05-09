package app.io;

import app.io.autoconfigure.IoServiceAutoConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;

class IoServiceAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(IoServiceAutoConfiguration.class));

    @Test
    void shouldCreateDefaultIoServiceBean() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(IoService.class);
            assertThat(context.getBean(IoService.class)).isInstanceOf(ConsoleIoService.class);
        });
    }

    @Test
    void shouldBackOffWhenCustomIoServiceBeanExists() {
        contextRunner
                .withUserConfiguration(CustomIoConfiguration.class)
                .run(context -> {
                    assertThat(context).hasSingleBean(IoService.class);
                    assertThat(context.getBean(IoService.class)).isSameAs(context.getBean("customIoService"));
                });
    }

    @Configuration(proxyBeanMethods = false)
    static class CustomIoConfiguration {

        @Bean
        IoService customIoService() {
            return new StubIoService();
        }
    }

    private static final class StubIoService implements IoService {

        @Override
        public void print(String message) {
        }

        @Override
        public void println(String message) {
        }

        @Override
        public String readLine() {
            return "";
        }
    }
}
