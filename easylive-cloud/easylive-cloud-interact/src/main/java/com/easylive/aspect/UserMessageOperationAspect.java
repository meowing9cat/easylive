package com.easylive.aspect;

import com.easylive.annotation.RecordUserMessage;
import com.easylive.component.RedisComponent;
import com.easylive.entity.dto.UserInfoRedisDto;
import com.easylive.entity.enums.MessageTypeEnum;
import com.easylive.entity.po.VideoComment;
import com.easylive.service.UserMessageService;
import com.easylive.service.VideoCommentService;
import com.easylive.utils.StringTools;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * 消息通知切面（interact 侧）：处理被 @RecordUserMessage 标记的方法，方法执行完成后给用户发消息
 * 发送人从请求头 token 对应的 redis 登录用户信息中取；
 * 消息接收人、重复校验、extend_json 组装都在 UserMessageService.sendUserMessage 里完成
 */
@Slf4j
@Aspect
@Component
public class UserMessageOperationAspect {

    /**
     * 按方法参数名读取 videoId、replyCommentId、content、reason
     */
    private static final ParameterNameDiscoverer PARAMETER_NAME_DISCOVERER = new DefaultParameterNameDiscoverer();

    @Resource
    private UserMessageService userMessageService;

    @Resource
    private RedisComponent redisComponent;

    @Resource
    private VideoCommentService videoCommentService;

    /**
     * 切点：所有标记了 @RecordUserMessage 的方法
     */
    @Pointcut("@annotation(com.easylive.annotation.RecordUserMessage)")
    public void pointCut() {
    }

    @Around("pointCut()")
    public Object interceptorDo(ProceedingJoinPoint point) throws Throwable {
        // 1、先执行原方法逻辑，拿到返回值
        Object result = point.proceed();
        // 2、原方法执行完成后发送消息，发消息失败不能影响原方法的结果
        try {
            MethodSignature methodSignature = (MethodSignature) point.getSignature();
            RecordUserMessage recordUserMessage = methodSignature.getMethod().getAnnotation(RecordUserMessage.class);
            if (recordUserMessage != null) {
                sendUserMessage(point, recordUserMessage.messageType());
            }
        } catch (Exception e) {
            log.error("发送用户消息失败", e);
        }
        return result;
    }

    /**
     * 读取方法参数、注解上的消息类型、当前登录用户，调用 service 发送消息
     */
    private void sendUserMessage(ProceedingJoinPoint point, MessageTypeEnum messageType) {
        // 发送人：请求头 token 对应的登录用户
        String sendUserId = getSendUserId();
        if (StringTools.isEmpty(sendUserId) || messageType == null) {
            return;
        }
        Map<String, Object> paramMap = getParamMap(point);
        String videoId = (String) paramMap.get("videoId");
        Integer replyCommentId = toInteger(paramMap.get("replyCommentId"));
        String content = (String) paramMap.get("content");
        String reason = (String) paramMap.get("reason");
        if (StringTools.isEmpty(videoId)) {
            return;
        }
        userMessageService.sendUserMessage(sendUserId, videoId, messageType.getType(), replyCommentId, content, reason);
    }

    /**
     * 取请求头 token，从 redis 中读取登录用户ID
     */
    private String getSendUserId() {
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (requestAttributes == null) {
            return null;
        }
        HttpServletRequest request = requestAttributes.getRequest();
        String token = request.getHeader(GlobalOperationAspect.TOKEN_HEADER);
        if (StringTools.isEmpty(token)) {
            return null;
        }
        UserInfoRedisDto userInfoRedisDto = redisComponent.getTokenUserInfo(token);
        return userInfoRedisDto == null ? null : userInfoRedisDto.getUserId();
    }

    /**
     * 按参数名取出方法参数（约定用 videoId、replyCommentId、content、reason 作为参数名）
     */
    private Map<String, Object> getParamMap(ProceedingJoinPoint point) {
        Map<String, Object> paramMap = new HashMap<>();
        MethodSignature methodSignature = (MethodSignature) point.getSignature();
        String[] paramNames = PARAMETER_NAME_DISCOVERER.getParameterNames(methodSignature.getMethod());
        if (paramNames == null) {
            return paramMap;
        }
        Object[] args = point.getArgs();
        for (int i = 0; i < paramNames.length && i < args.length; i++) {
            paramMap.put(paramNames[i], args[i]);
        }
        return paramMap;
    }

    /**
     * 评论ID 转 Integer（不同接口可能用 Integer、Long 或 String 接收）
     */
    private Integer toInteger(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        String str = String.valueOf(value);
        return StringTools.isEmpty(str) ? null : Integer.valueOf(str);
    }
}

