package com.ecommerce.productservice.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class PerformanceAspect {

    private static final Logger log = LoggerFactory.getLogger(PerformanceAspect.class);

    // Runs around any method annotated with @TrackExecutionTime
    @Around("@annotation(com.ecommerce.productservice.aspect.TrackExecutionTime)")
    public Object trackExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();

        Object result = joinPoint.proceed();

        long duration = System.currentTimeMillis() - start;
        String methodName = joinPoint.getSignature().toShortString();

        if (duration > 500) {
            log.warn("⚠ SLOW METHOD: {} took {}ms", methodName, duration);
        } else {
            log.debug("⏱ {} took {}ms", methodName, duration);
        }

        return result;
    }
}
