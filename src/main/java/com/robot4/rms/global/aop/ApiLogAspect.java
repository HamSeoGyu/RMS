package com.robot4.rms.global.aop;

import com.robot4.rms.global.security.LoginAccount;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.UUID;

@Slf4j
@Aspect
@Component
public class ApiLogAspect {

    @Around("execution(* com.robot4.rms..controller..*(..))")
    public Object logApi(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        String requestId = UUID.randomUUID().toString().substring(0, 8);

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String controllerName = signature.getDeclaringType().getSimpleName();
        String methodName = signature.getMethod().getName();

        HttpServletRequest request = getRequest();
        HttpServletResponse response = getResponse();

        String httpMethod = request != null ? request.getMethod() : "-";
        String uri = request != null ? request.getRequestURI() : "-";
        String queryString = request != null ? request.getQueryString() : null;
        String fullUri = queryString == null ? uri : uri + "?" + queryString;

        LoginAccount loginAccount = getLoginAccount();

        String accountInfo = loginAccount == null
                ? "anonymous"
                : "accountId=" + loginAccount.accountId()
                + ", loginId=" + loginAccount.loginId()
                + ", role=" + loginAccount.roleCd()
                + ", orgType=" + loginAccount.organizationTypeCd()
                + ", orgId=" + loginAccount.organizationId();

        log.info("[API START] requestId={}, method={}, uri={}, handler={}.{}, user={}",
                requestId,
                httpMethod,
                fullUri,
                controllerName,
                methodName,
                accountInfo
        );

        try {
            Object result = joinPoint.proceed();

            long elapsedTime = System.currentTimeMillis() - startTime;
            int status = response != null ? response.getStatus() : 200;

            log.info("[API END] requestId={}, status={}, elapsed={}ms, handler={}.{}",
                    requestId,
                    status,
                    elapsedTime,
                    controllerName,
                    methodName
            );

            return result;
        } catch (Exception e) {
            long elapsedTime = System.currentTimeMillis() - startTime;

            log.warn("[API FAIL] requestId={}, elapsed={}ms, handler={}.{}, exception={}, message={}",
                    requestId,
                    elapsedTime,
                    controllerName,
                    methodName,
                    e.getClass().getSimpleName(),
                    e.getMessage()
            );

            throw e;
        }
    }

    private HttpServletRequest getRequest() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if (attributes == null) {
            return null;
        }

        return attributes.getRequest();
    }

    private HttpServletResponse getResponse() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if (attributes == null) {
            return null;
        }

        return attributes.getResponse();
    }

    private LoginAccount getLoginAccount() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof LoginAccount loginAccount) {
            return loginAccount;
        }

        return null;
    }
}