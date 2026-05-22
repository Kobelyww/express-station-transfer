package com.zjj.transfer.security;

import com.zjj.transfer.common.BusinessException;
import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    private final JwtUtil jwtUtil;

    public AuthInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) return true;
        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            throw new BusinessException("未登录或令牌无效");
        }
        try {
            Claims claims = jwtUtil.parse(auth.substring(7));
            UserContext ctx = new UserContext();
            ctx.setUserId(claims.get("userId", Long.class));
            ctx.setUsername(claims.getSubject());
            ctx.setRole(claims.get("role", String.class));
            ctx.setStationId(claims.get("stationId", Long.class));
            UserContext.set(ctx);
            return true;
        } catch (Exception e) {
            throw new BusinessException("令牌已过期或无效");
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }
}
