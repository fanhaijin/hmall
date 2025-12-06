package com.hmall.gateway.filters;

import cn.hutool.core.text.AntPathMatcher;
import cn.hutool.http.HttpStatus;
import com.hmall.gateway.config.AuthProperties;
import com.hmall.gateway.utils.JwtTool;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;
@RequiredArgsConstructor//  构造函数注入
@Component
public class AuthGlobalFilter implements GlobalFilter, Ordered {
    private final AuthProperties authProperties;
    private final JwtTool jwtTool;
    private final AntPathMatcher antPathMatcher = new AntPathMatcher();
//    网关服务向其他服务之间传输的数据，相当于发送一次请求，包含请求头和请求体
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        //1.获取request对象
        ServerHttpRequest request = exchange.getRequest();
        //2.判断是否需要做登录拦截
        if (isExclude(request.getPath().toString())) {
            // 放行
            return chain.filter(exchange);
        }
        //3.获取token
        String token = null;
        List<String> headers = request.getHeaders().get("authorization");
        if (headers != null && !headers.isEmpty()) {
            token = headers.get(0);
        }
        //4.校验并解析token
        Long userId = null;
        try {
            userId = jwtTool.parseToken(token);
        } catch (Exception e) {
            //401:未授权,设置响应状态码为401
            ServerHttpResponse response = exchange.getResponse();
            response.setRawStatusCode(HttpStatus.HTTP_UNAUTHORIZED);
            return response.setComplete(); //终止
        }
        //5.传递用户信息
        String userInfo = userId.toString();
        ServerWebExchange Swe = exchange.mutate()
                .request(b -> b.header("user-info", userInfo))
                .build();
        //6.放行
        return chain.filter(Swe);
    }
    @Override
    public int getOrder() {
        return 0;
    }
    boolean isExclude(String path){
        for(String excludePath:authProperties.getExcludePaths()){
            if(antPathMatcher.match(excludePath,path)){
                return true;
            }
        }
        return false;
    }
}
