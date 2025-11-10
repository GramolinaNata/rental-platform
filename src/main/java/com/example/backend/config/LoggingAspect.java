
package com.example.backend.config;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    @Before("execution(* com.example.backend.controller.*.*(..))")
    public void logBeforeRequest(JoinPoint joinPoint) {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();

            logger.info("=== Incoming Request ===");
            logger.info("URL: {} {}", request.getMethod(), request.getRequestURL().toString());
            logger.info("Class Method: {}.{}",
                    joinPoint.getSignature().getDeclaringTypeName(),
                    joinPoint.getSignature().getName());
            logger.info("IP: {}", request.getRemoteAddr());

            if (joinPoint.getArgs().length > 0) {
                logger.debug("Request Args: {}", Arrays.toString(joinPoint.getArgs()));
            }
        }
    }

    @AfterReturning(pointcut = "execution(* com.example.backend.controller.*.*(..))", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        logger.info("=== Request Completed ===");
        logger.info("Method: {}.{}",
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName());
        logger.debug("Response: {}", result != null ? result.toString() : "null");
    }

    @AfterThrowing(pointcut = "execution(* com.example.backend.controller.*.*(..))", throwing = "error")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable error) {
        logger.error("=== Request Failed ===");
        logger.error("Method: {}.{}",
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName());
        logger.error("Exception: {}", error.getMessage());
        logger.error("Stack trace:", error);
    }

    @Around("execution(* com.example.backend.service.*.*(..))")
    public Object logServiceMethodExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();

        Object result = joinPoint.proceed();

        long executionTime = System.currentTimeMillis() - start;

        logger.info("Service Method: {}.{} executed in {} ms",
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName(),
                executionTime);

        if (executionTime > 1000) {
            logger.warn("SLOW OPERATION DETECTED: {} ms", executionTime);
        }

        return result;
    }

    @Before("execution(* com.example.backend.repository.*.*(..))")
    public void logDatabaseOperation(JoinPoint joinPoint) {
        logger.debug("DB Operation: {}.{}",
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName());
    }
}
