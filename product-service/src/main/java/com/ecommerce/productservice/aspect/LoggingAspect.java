package com.ecommerce.productservice.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    // Runs around ALL methods in service package
    @Around("execution(* com.ecommerce.productservice.service.*.*(..))")
    public Object logServiceMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();
        Object[] args = joinPoint.getArgs();

        log.info("→ Calling {} with args: {}", methodName, args);
        long start = System.currentTimeMillis();

        Object result = joinPoint.proceed(); // execute the actual method

        long duration = System.currentTimeMillis() - start;
        log.info("← {} returned in {}ms", methodName, duration);

        return result;
    }

    // Logs exceptions thrown from service methods
    @AfterThrowing(pointcut = "execution(* com.ecommerce.productservice.service.*.*(..))", throwing = "ex")
    public void logExceptions(Exception ex) {
        log.error("✖ Exception: {} — {}", ex.getClass().getSimpleName(), ex.getMessage());
    }
}
