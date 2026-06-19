package com.robot4.rms.global.aop;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
public class ServicePerformanceAspect {

    private static final long SLOW_STANDARD_MS = 500;

    @Around("execution(* com.robot4.rms..service..*(..))")
    public Object logSlowService(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String serviceName = signature.getDeclaringType().getSimpleName();
        String methodName = signature.getMethod().getName();

        try {
            Object result = joinPoint.proceed();

            long elapsedTime = System.currentTimeMillis() - startTime;

            if (elapsedTime >= SLOW_STANDARD_MS) {
                log.warn("[SLOW SERVICE] {}.{} elapsed={}ms",
                        serviceName,
                        methodName,
                        elapsedTime
                );
            }

            return result;
        } catch (Exception e) {
            long elapsedTime = System.currentTimeMillis() - startTime;

            // CRLF_INJECTION_LOGS: e.getMessage()는 외부 입력이 포함될 수 있으므로 s()로 sanitize
            log.warn("[SERVICE FAIL] {}.{} elapsed={}ms, exception={}, message={}",
                    serviceName,
                    methodName,
                    elapsedTime,
                    e.getClass().getSimpleName(),
                    s(e.getMessage())
            );

            throw e;
        }
    }

    /**
     * CRLF_INJECTION_LOGS 방어 — 외부 수신 문자열을 로그에 출력하기 전에 개행/탭 문자를 '_'로 치환.
     */
    private String s(String input) {
        if (input == null) return "";
        return input.replaceAll("[\r\n\t]", "_");
    }
}