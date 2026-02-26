package com.example.demo.controller;

import com.xiaoming.guard.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * 演示控制器
 * 展示接口防护组件的各种用法
 */
@RestController
@RequestMapping("/api")
@Tag(name = "接口防护演示", description = "限流、熔断、IP黑白名单等功能演示")
public class DemoController {

    private final Random random = new Random();

    /**
     * 1. 限流演示 - 全局限流
     * 限制每秒最多 10 个请求
     */
    @Operation(
        summary = "全局限流演示",
        description = "限制每秒最多 10 个请求，超过则返回 429 错误"
    )
    @GetMapping("/rate-limit/default")
    @RateLimit(qps = 10, message = "请求过于频繁，请稍后再试")
    public Map<String, Object> rateLimitDefault() {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "请求成功");
        result.put("type", "全局限流演示");
        return result;
    }

    /**
     * 2. 限流演示 - 按 IP 限流
     * 每个 IP 每秒最多 5 个请求
     */
    @Operation(
        summary = "IP限流演示",
        description = "每个 IP 每秒最多 5 个请求，适合防止单 IP 恶意刷接口"
    )
    @GetMapping("/rate-limit/ip")
    @RateLimit(limitType = RateLimit.LimitType.IP, qps = 5, message = "您的 IP 请求过于频繁")
    public Map<String, Object> rateLimitByIp() {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "请求成功");
        result.put("type", "IP 限流演示");
        return result;
    }

    /**
     * 3. 限流演示 - 按接口限流
     * 每个接口每秒最多 20 个请求
     */
    @Operation(
        summary = "接口限流演示",
        description = "按接口路径限流，每秒最多 20 个请求"
    )
    @GetMapping("/rate-limit/api")
    @RateLimit(limitType = RateLimit.LimitType.API, qps = 20)
    public Map<String, Object> rateLimitByApi() {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "请求成功");
        result.put("type", "API 限流演示");
        return result;
    }

    /**
     * 4. 熔断演示
     * 模拟随机失败，触发熔断
     */
    @Operation(
        summary = "熔断演示",
        description = "模拟 60% 失败率，触发熔断后自动降级，熔断 30 秒后进入半开状态"
    )
    @GetMapping("/circuit-breaker")
    @CircuitBreaker(
        name = "demo-circuit-breaker",
        failureRateThreshold = 50,
        slidingWindowSize = 10,
        minimumNumberOfCalls = 5,
        waitDurationInOpenState = 30000,
        fallbackMethod = "circuitBreakerFallback",
        message = "服务暂时不可用，已触发熔断"
    )
    public Map<String, Object> circuitBreakerDemo() {
        // 模拟 60% 的失败率
        if (random.nextInt(100) < 60) {
            throw new RuntimeException("模拟服务异常");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "请求成功");
        result.put("type", "熔断演示 - 正常响应");
        return result;
    }

    /**
     * 熔断降级方法
     */
    public Map<String, Object> circuitBreakerFallback() {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "这是降级响应");
        result.put("type", "熔断演示 - 降级数据");
        result.put("data", "从缓存或默认值获取的数据");
        return result;
    }

    /**
     * 5. IP 黑名单演示
     */
    @Operation(
        summary = "IP黑名单演示",
        description = "拦截黑名单中的 IP (192.168.1.100, 10.0.0.50)，返回 403 错误"
    )
    @GetMapping("/ip-blacklist")
    @IpBlacklist(value = {"192.168.1.100", "10.0.0.50"}, message = "您的 IP 在黑名单中")
    public Map<String, Object> ipBlacklistDemo() {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "请求成功");
        result.put("type", "IP 黑名单演示");
        return result;
    }

    /**
     * 6. IP 白名单演示
     */
    @Operation(
        summary = "IP白名单演示",
        description = "仅允许白名单中的 IP (127.0.0.1, 192.168.1.1) 访问，其他返回 403"
    )
    @GetMapping("/ip-whitelist")
    @IpWhitelist(value = {"127.0.0.1", "192.168.1.1"}, message = "您的 IP 不在白名单中")
    public Map<String, Object> ipWhitelistDemo() {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "请求成功");
        result.put("type", "IP 白名单演示");
        return result;
    }

    /**
     * 7. 组合使用 - 限流 + 熔断
     */
    @Operation(
        summary = "组合防护演示",
        description = "同时使用限流(QPS=5)和熔断(失败率60%)，展示多重防护效果"
    )
    @GetMapping("/combined")
    @RateLimit(qps = 5)
    @CircuitBreaker(
        name = "combined-circuit-breaker",
        failureRateThreshold = 60,
        fallbackMethod = "combinedFallback"
    )
    public Map<String, Object> combinedDemo() {
        if (random.nextInt(100) < 30) {
            throw new RuntimeException("模拟异常");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "请求成功");
        result.put("type", "组合防护演示");
        return result;
    }

    public Map<String, Object> combinedFallback() {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "降级响应");
        result.put("type", "组合防护 - 降级");
        return result;
    }

    /**
     * 8. 健康检查接口（无防护）
     */
    @Operation(
        summary = "健康检查",
        description = "无防护的健康检查接口，返回服务状态"
    )
    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("status", "UP");
        result.put("timestamp", System.currentTimeMillis());
        return result;
    }
}
