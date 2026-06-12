package example.aspect;

import example.dao.OperationLogRepository;
import example.user.OperationLog;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private final OperationLogRepository logRepository;
    private final HttpServletRequest request;

    @AfterReturning("@annotation(example.aspect.LogOperation)")
    public void afterReturning(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        LogOperation annotation = signature.getMethod().getAnnotation(LogOperation.class);
        String action = annotation.value();

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        String ip = request.getRemoteAddr();

        OperationLog log = new OperationLog();
        log.setOperator(username);
        log.setAction(action);
        log.setIp(ip);
        logRepository.save(log);
    }
}

