package com.example.demo.config;

import com.xiaoming.guard.spi.RateLimitKeyGenerator;
import com.xiaoming.guard.spi.RateLimitResponseHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 自定义限流配置
 * 演示扩展接口的使用
 */
@Configuration
public class CustomRateLimitConfig {

    /**
     * 自定义限流 Key 生成器
     * 示例：按用户ID + 接口路径生成 Key
     */
    @Bean
    public RateLimitKeyGenerator customRateLimitKeyGenerator() {
        return (request, rateLimit, methodName) -> {
            // 从 Header 获取用户ID
            String userId = request.getHeader("X-User-Id");
            if (userId == null || userId.isEmpty()) {
                userId = "anonymous";
            }
            
            // 组合 Key：用户ID + 接口路径
            return "custom:" + userId + ":" + request.getRequestURI();
        };
    }

    /**
     * 自定义限流响应处理器
     * 示例：返回自定义格式的 JSON 响应
     */
    @Bean
    public RateLimitResponseHandler customRateLimitResponseHandler() {
        return new RateLimitResponseHandler() {
            private final ObjectMapper objectMapper = new ObjectMapper();
            
            @Override
            public void handle(HttpServletRequest request, HttpServletResponse response, String message) throws IOException {
                response.setStatus(429);
                response.setContentType("application/json;charset=UTF-8");
                
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("errorCode", "RATE_LIMIT_EXCEEDED");
                result.put("errorMessage", message);
                result.put("timestamp", LocalDateTime.now().toString());
                result.put("path", request.getRequestURI());
                result.put("suggestion", "请稍后再试，或联系客服");
                
                response.getWriter().write(objectMapper.writeValueAsString(result));
            }
        };
    }
}
