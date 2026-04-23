package app.logging;

import app.annotations.LogItPleaseWithCustomProxy;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;

@Component
@ConditionalOnProperty(prefix = "app.logging", name = "enabled", havingValue = "true")
public class LoggingBeanPostProcessor implements BeanPostProcessor, Ordered {

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (hasMethodsToLog(bean)) {
            var interfaces = bean.getClass().getInterfaces();
            if (interfaces.length == 0) {
                return bean;
            }

            var invocationHandler = (InvocationHandler) (proxy, method, args) -> {
                Method targetMethod = bean.getClass()
                        .getMethod(method.getName(), method.getParameterTypes());

                try {
                    if (targetMethod.isAnnotationPresent(LogItPleaseWithCustomProxy.class)) {
                        String argsToLog = args == null ? "[]" : Arrays.toString(args);

                        System.out.println("[proxy LOG] Начал проксировать метод: " + method.getName());
                        System.out.println("[proxy LOG] Аргументы метода: " + argsToLog);

                        long start = System.currentTimeMillis();

                        Object result = targetMethod.invoke(bean, args);

                        long executionTime = System.currentTimeMillis() - start;
                        System.out.println("[proxy LOG] Закончил проксирование метода: "
                                + method.getName() + " за " + executionTime + " мс");
                        System.out.println("[proxy LOG] Результат: " + result);

                        return result;
                    }

                    return targetMethod.invoke(bean, args);

                } catch (InvocationTargetException e) {
                    System.out.println("[proxy LOG] Ошибка в методе " + method.getName() + ": " + e.getCause());
                    throw e.getCause();
                }
            };

            return Proxy.newProxyInstance(
                    bean.getClass().getClassLoader(),
                    interfaces,
                    invocationHandler
            );
        }

        return bean;
    }

    private boolean hasMethodsToLog(Object bean) {
        for (Method method : bean.getClass().getDeclaredMethods()) {
            if (method.isAnnotationPresent(LogItPleaseWithCustomProxy.class)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }
}
