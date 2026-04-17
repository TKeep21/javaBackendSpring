package io;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.PriorityOrdered;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class IoServiceReplacementBeanPostProcessor implements BeanPostProcessor, PriorityOrdered, EnvironmentAware {

    private Environment environment;

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        boolean useNewIoService = Boolean.parseBoolean(environment.getProperty("use-new-ioservice", "false"));
        if (useNewIoService && "ioService".equals(beanName) && bean instanceof DeprecatedIoService) {
            return new ConsoleIoService();
        }
        return bean;
    }

    @Override
    public int getOrder() {
        return PriorityOrdered.HIGHEST_PRECEDENCE;
    }

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }
}
