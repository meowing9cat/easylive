package com.easylive.aspect;

import com.easylive.annotation.GlobalInterceptor;
import com.easylive.component.RedisComponent;
import com.easylive.entity.dto.UserInfoRedisDto;
import com.easylive.entity.enums.ResponseCodeEnum;
import com.easylive.exception.BusinessException;
import com.easylive.utils.StringTools;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;

/**
 * 全局操作切面：处理被 @GlobalInterceptor 标记的方法，统一做登录校验
 */
@Aspect
@Component
public class GlobalOperationAspect {

    /**
     * web 端登录 token 的请求头名称
     */
    public static final String TOKEN_HEADER = "token";

    /**
     * 登录用户信息在 request 中的属性名，controller 可直接复用，避免重复查 redis
     */
    public static final String REQUEST_ATTR_USER_INFO = "userInfoRedis";

    @Resource
    private RedisComponent redisComponent;

    /**
     * 切点：所有标记了 @GlobalInterceptor 的方法
     */
    @Pointcut("@annotation(com.easylive.annotation.GlobalInterceptor)")
    public void pointCut() {
    }

    @Around("pointCut()")
    public Object interceptorDo(ProceedingJoinPoint point) throws Throwable {
        Method method = ((MethodSignature) point.getSignature()).getMethod();
        GlobalInterceptor globalInterceptor = method.getAnnotation(GlobalInterceptor.class);
        if (globalInterceptor != null && globalInterceptor.checkLogin()) {
            UserInfoRedisDto userInfoRedisDto = getLoginUserInfo();
            if (userInfoRedisDto == null) {
                throw new BusinessException(ResponseCodeEnum.CODE_901);
            }
            ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (requestAttributes != null) {
                requestAttributes.setAttribute(REQUEST_ATTR_USER_INFO, userInfoRedisDto, RequestAttributes.SCOPE_REQUEST);
            }
        }
        return point.proceed();
    }

    /**
     * 从请求头 token 读取 redis 中的登录用户信息，未登录返回 null
     */
    private UserInfoRedisDto getLoginUserInfo() {
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (requestAttributes == null) {
            return null;
        }
        HttpServletRequest request = requestAttributes.getRequest();
        String token = request.getHeader(TOKEN_HEADER);
        if (StringTools.isEmpty(token)) {
            return null;
        }
        return redisComponent.getTokenUserInfo(token);
    }
}
