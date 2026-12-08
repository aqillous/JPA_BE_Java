package ABB.Tech.Class2.test.logging;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Slf4j
@Aspect
@Component
public class LoggingAspect {

    private static final Set<String> SENSITIVE_WORDS =
            Set.of("password", "passwd", "secret", "token", "authorization", "apikey");

    @Pointcut("within(* ABB.Tech.Class2.test.controller..*)")
    public void controllerLayer() {
    }

    @Pointcut("within(ABB.Tech.Class2.test.service..*)")
    public void serviceLayer() {
    }

    @Around("controllerLayer() || serviceLayer()")
    public Object logAround(ProceedingJoinPoint pjp) throws Throwable {

        Class<?> target = pjp.getTarget().getClass();
        boolean controller = target.getPackageName().contains("controller");
        String method = target.getSimpleName() + "." + pjp.getSignature().getName();

        write(controller, "--> {} args={}", method, safeArgs(pjp));
        long start = System.currentTimeMillis();
        try {
            Object result = pjp.proceed();
            write(controller, "<-- {} ({} ms)", method, System.currentTimeMillis() - start);
            return result;
        } catch (Throwable ex) {
            write(controller, "<x- {} ({} ms) {}: {}", method,
                    System.currentTimeMillis() - start, ex.getClass().getSimpleName(), ex.getMessage());
            throw ex;
        }

    }

    private void write(boolean controller , String format , Object... args){

        if(controller){
            log.info(format, args);
        }else{
            log.debug(format, args);
        }

    }

    private List<Object> safeArgs(ProceedingJoinPoint pjp){
        Object[] values = pjp.getArgs();
        String[] names = ((MethodSignature) pjp.getSignature()).getParameterNames();
        List<Object> result = new ArrayList<>(values.length);
        for (int i = 0; i < values.length; i++) {
            String name = (names != null && i < names.length) ? names[i].toLowerCase(Locale.ROOT) : "";
            boolean sensitive = SENSITIVE_WORDS.stream().anyMatch(name::contains);
            result.add(sensitive ? "***" : values[i]);
        }
        return result;
    }



}
