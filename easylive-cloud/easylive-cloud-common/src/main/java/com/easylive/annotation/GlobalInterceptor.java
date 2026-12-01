package com.easylive.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 全局拦截注解，标记在 controller 方法上，由 GlobalOperationAspect 统一处理
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface GlobalInterceptor {

    /**
     * 是否需要登录校验，默认不需要
     */
    boolean checkLogin() default false;
}

