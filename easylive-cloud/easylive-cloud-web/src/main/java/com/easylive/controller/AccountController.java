package com.easylive.controller;

import com.easylive.component.RedisComponent;
import com.easylive.entity.constants.Constants;
import com.easylive.entity.dto.UserInfoRedisDto;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.exception.BusinessException;
import com.easylive.service.UserInfoService;
import com.easylive.utils.StringTools;
import com.wf.captcha.ArithmeticCaptcha;
import org.apache.commons.codec.digest.DigestUtils;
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
    private UserInfoService userInfoService;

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
     * 注册
     *
     * @param email          邮箱
     * @param password       密码
     * @param nickName       昵称
     * @param checkCode      验证码答案
     * @param checkCodeToken 验证码 token
     */
    @PostMapping("/register")
    public ResponseVO register(@NotEmpty String email,@NotEmpty String password,@NotEmpty String nickName,
                               @NotEmpty String checkCode, @NotEmpty String checkCodeToken) {
        // 校验验证码（无论成功失败都删除）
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
        userInfoService.register(email, password, nickName);
        return getSuccessResponseVO(null);
    }

    /**
     * 登录
     *
     * @param email          邮箱
     * @param password       密码
     * @param checkCode      验证码答案
     * @param checkCodeToken 验证码 token
     */
    @PostMapping("/login")
    public ResponseVO login(@NotEmpty String email, @NotEmpty String password, @NotEmpty String checkCode, @NotEmpty String checkCodeToken,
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
        UserInfoRedisDto userInfoRedisDto = userInfoService.login(email, password, getIpAddr());
        // token 保存到 Cookie，供无法携带请求头的文件访问（/file）使用
        saveToken2Cookie(response, userInfoRedisDto.getToken());
        return getSuccessResponseVO(userInfoRedisDto);
    }

    /**
     * 自动登录：从 redis 中获取登录用户信息，临近过期时重新保存（续期）
     */
    @PostMapping("/autoLogin")
    public ResponseVO autoLogin(HttpServletResponse response) {
        UserInfoRedisDto userInfoRedis = getUserInfoRedis();
        if (userInfoRedis == null) {
            return getSuccessResponseVO(null);
        }
        // 过期时间在一天以内，参照登录重新生成token并保存到redis
        Long expireAt = userInfoRedis.getExpireAt();
        if (expireAt == null || expireAt - System.currentTimeMillis() <= Constants.ONE_DAY_MILLISECOND) {
            redisComponent.saveTokenUserInfo(userInfoRedis);
        }
        // 续期后 token 可能已变化，同步刷新 Cookie，避免 Cookie 里的旧 token 取不到用户
        saveToken2Cookie(response, userInfoRedis.getToken());
        return getSuccessResponseVO(userInfoRedis);
    }

    /**
     * 登录 token 写入 Cookie，供无法携带请求头的文件访问（/file）使用
     */
    private void saveToken2Cookie(HttpServletResponse response, String token) {
        Cookie cookie = new Cookie(Constants.TOKEN_WEB, token);
        cookie.setPath("/");
        cookie.setMaxAge((int) (Constants.LOGIN_TOKEN_EXPIRE / 1000));
        response.addCookie(cookie);
    }
}

