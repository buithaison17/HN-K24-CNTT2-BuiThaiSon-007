package exception;

import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ExceptionLoggingAspect {
    private static final Logger log = LoggerFactory.getLogger(ExceptionLoggingAspect.class);

    @AfterThrowing(
        pointcut = "within(@org.springframework.stereotype.Service *)",
        throwing = "exception"
    )
    public void logException(Exception exception) {
        log.error("Service exception occurred: {}", exception.getMessage(), exception);
    }
}
