package com.easylive.controller;

import com.easylive.component.RedisComponent;
import com.easylive.entity.config.AppConfig;
import com.easylive.entity.constants.Constants;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.exception.BusinessException;
import com.easylive.utils.StringTools;
import com.wf.captcha.ArithmeticCaptcha;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/account")
@Validated
public class AccountController extends ABaseController {

    @Resource
    private RedisComponent redisComponent;

    @Resource
    private AppConfig appConfig;

    /**
     * 获取图片验证码（数字运算）
     */
    @PostMapping("/getCheckCode")
    public ResponseVO getCheckCode() {
        // 宽度、高度、位数
        ArithmeticCaptcha captcha = new ArithmeticCaptcha(100, 42);
        // 验证码答案
        String checkCode = captcha.text();
        // 保存到 redis（有效期5分钟），返回验证码 token
        String checkCodeToken = redisComponent.saveCheckCode(checkCode);
        // base64 图片
        String checkCodeBase64 = captcha.toBase64();
        Map<String, String> result = new HashMap<>();
        result.put("checkCodeToken", checkCodeToken);
        result.put("checkCodeBase64", checkCodeBase64);
        return getSuccessResponseVO(result);
    }

    /**
     * 登录
     *
     * @param account        账号
     * @param password       密码
     * @param checkCode      验证码答案
     * @param checkCodeToken 验证码 token
     */
    @PostMapping("/login")
    public ResponseVO login(@NotEmpty String account, @NotEmpty String password, @NotEmpty String checkCode, @NotEmpty String checkCodeToken,
                            HttpServletResponse response) {
        String checkCodeRedis = redisComponent.getCheckCode(checkCodeToken);
        try {
            if (StringTools.isEmpty(checkCodeRedis)) {
                throw new BusinessException("验证码已失效，请重新获取");
            }
            if (!checkCodeRedis.equalsIgnoreCase(checkCode)) {
                throw new BusinessException("验证码不正确");
            }
        } finally {
            redisComponent.deleteCheckCode(checkCodeToken);
        }
        // 账号、密码从配置（Nacos）中读取，任意错误都提示“账号或密码错误”
        if (!appConfig.getAdminAccount().equals(account) || !appConfig.getAdminPassword().equals(password)) {
            throw new BusinessException("账号或密码错误");
        }
        // 保存 token - 管理员账号，返回 token
        String token = redisComponent.saveTokenAdminInfo(account);
        // token 保存到 Cookie，供无法携带请求头的文件访问（/file）使用
        Cookie cookie = new Cookie(Constants.TOKEN_ADMIN, token);
        cookie.setPath("/");
        cookie.setMaxAge((int) (Constants.LOGIN_TOKEN_EXPIRE / 1000));
        response.addCookie(cookie);
        return getSuccessResponseVO(token);
    }
}

