package com.shavit.course_registration_system.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    // Apply to all methods in Service package
    @Around("execution(* com.shavit.course_registration_system.service..*(..))")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();

        String className = joinPoint.getSignature().getDeclaringTypeName();
        String methodName = joinPoint.getSignature().getName();

        logger.info(">>> Enter: {}.{}()", className, methodName);

        try {
            Object result = joinPoint.proceed(); // Run the actual method

            long duration = System.currentTimeMillis() - startTime;
            logger.info("<<< Exit: {}.{}() - Time taken: {} ms", className, methodName, duration);

            return result;
        } catch (Throwable e) {
            logger.error("!!! Exception in {}.{}(): {}", className, methodName, e.getMessage());
            throw e;
        } finally {
            MDC.clear(); // Clean up
        }
    }
}