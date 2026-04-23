package app.logging;


import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Aspect
@Component
@ConditionalOnProperty(prefix = "app.logging", name = "enabled", havingValue = "true")
public class LoggingAspect {
    @Around( "@annotation(app.annotations.LogItPleaseWithAspect)")
    public Object log(ProceedingJoinPoint joinPoint) throws Throwable{
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        System.out.println("[aspect LOG] Начало метода: " + methodName);
        System.out.println("[aspect LOG] аргументы метода: " + java.util.Arrays.toString(args));

        long start = System.currentTimeMillis();

        try {

            Object result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - start;
            System.out.println("[aspect LOG] Метод [" + methodName + "] завершен за " + executionTime + " мс");
            System.out.println("[aspect LOG] Результат: " + result);
            return result;
        }catch (Throwable throwable){
            System.out.println("[aspect LOG] ошибка в методе " + methodName + ": " + throwable.getMessage());
            throw throwable;

        }

    }
}
