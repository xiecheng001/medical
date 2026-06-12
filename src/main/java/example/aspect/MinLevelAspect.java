package example.aspect;

import example.dao.UserRepository;
import example.user.User;
import example.services.MinLevel;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
public class MinLevelAspect {

    private final UserRepository userRepository;

    @Around("@annotation(minLevel)")
    public Object checkMinLevel(ProceedingJoinPoint joinPoint, MinLevel minLevel) throws Throwable {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("未登录");
        }

        String username = authentication.getName();
        User user = userRepository.findByName(username);
        int requiredLevel = minLevel.value();

        if (user == null || user.getLevel() < requiredLevel) {
            throw new AccessDeniedException("权限不足，需要级别 " + requiredLevel);
        }

        return joinPoint.proceed();
    }
}
