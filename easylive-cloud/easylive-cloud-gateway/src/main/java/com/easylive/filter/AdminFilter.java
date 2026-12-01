package com.easylive.filter;

import com.easylive.entity.constants.Constants;
import com.easylive.entity.enums.ResponseCodeEnum;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.utils.JsonUtils;
import com.easylive.utils.StringTools;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.http.HttpCookie;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;

@Component
public class AdminFilter extends AbstractGatewayFilterFactory<Object> {

    protected static final String STATUS_ERROR = "error";

    /**
     * 登录 token 请求头
     */
    private static final String TOKEN = "token";

    /**
     * 登录相关接口路径（获取验证码、登录），不校验登录态
     */
    private static final String PATH_ACCOUNT = "/account/";

    /**
     * 文件访问路径（无法携带请求头，token 从 Cookie 取）
     */
    private static final String PATH_FILE = "/file/";

    @Resource
    private ReactiveStringRedisTemplate reactiveStringRedisTemplate;

    @Override
    public GatewayFilter apply(Object config) {
        return (ServerWebExchange exchange, GatewayFilterChain chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            String path = request.getPath().value();
            // 登录相关接口不拦截（如 /admin/account/getCheckCode、/admin/account/login）
            if (path.contains(PATH_ACCOUNT)) {
                return chain.filter(exchange);
            }
            // 获取 token：文件访问（/file）无法携带请求头，从 Cookie 中获取；其它从请求头获取
            String token;
            if (path.contains(PATH_FILE)) {
                token = getTokenFromCookie(request);
            } else {
                token = request.getHeaders().getFirst(TOKEN);
            }
            if (StringTools.isEmpty(token)) {
                return buildUnLoginResponse(exchange);
            }
            // 到 redis 中检查是否已登录
            return reactiveStringRedisTemplate.hasKey(Constants.REDIS_KEY_TOKEN_ADMIN_INFO + token)
                    .flatMap(hasKey -> Boolean.TRUE.equals(hasKey) ? chain.filter(exchange) : buildUnLoginResponse(exchange));
        };
    }

    /**
     * 从 Cookie 中获取管理员登录 token
     */
    private String getTokenFromCookie(ServerHttpRequest request) {
        HttpCookie cookie = request.getCookies().getFirst(Constants.TOKEN_ADMIN);
        return cookie == null ? null : cookie.getValue();
    }

    /**
     * 未登录（token 不存在或已过期）响应
     */
    private Mono<Void> buildUnLoginResponse(ServerWebExchange exchange) {
        ResponseVO responseVO = new ResponseVO();
        responseVO.setStatus(STATUS_ERROR);
        responseVO.setCode(ResponseCodeEnum.CODE_901.getCode());
        responseVO.setInfo(ResponseCodeEnum.CODE_901.getMsg());
        ServerHttpResponse response = exchange.getResponse();
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        DataBuffer dataBuffer = response.bufferFactory()
                .wrap(JsonUtils.convertObj2Json(responseVO).getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(dataBuffer));
    }
}

