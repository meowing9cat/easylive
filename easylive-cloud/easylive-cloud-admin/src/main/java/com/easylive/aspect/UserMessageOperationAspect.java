package com.easylive.aspect;

import com.easylive.annotation.RecordUserMessage;
import com.easylive.api.consumer.InteractClient;
import com.easylive.entity.enums.MessageTypeEnum;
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

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * 消息通知切面（admin 侧）：处理被 @RecordUserMessage 标记的方法，方法执行完成后给用户发消息
 * user_message 表归属 interact 服务，这里通过内部接口落库；
 * 管理员没有用户ID，消息的发送人为空（系统消息）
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
    private InteractClient interactClient;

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
     * 读取方法参数与注解上的消息类型，调用 interact 发送消息
     */
    private void sendUserMessage(ProceedingJoinPoint point, MessageTypeEnum messageType) {
        Map<String, Object> paramMap = getParamMap(point);
        String videoId = (String) paramMap.get("videoId");
        Integer replyCommentId = toInteger(paramMap.get("replyCommentId"));
        String content = (String) paramMap.get("content");
        String reason = (String) paramMap.get("reason");
        if (StringTools.isEmpty(videoId) || messageType == null) {
            return;
        }
        interactClient.sendUserMessage(videoId, messageType.getType(), replyCommentId, content, reason);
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

