package com.example.demo.controller;

import com.xiaoming.guard.annotation.RateLimit;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 限流功能完整演示控制器
 * 展示 interface-guard 支持的所有限流类型和方式
 */
@RestController
@RequestMapping("/api/rate-limit")
@Tag(name = "限流功能演示", description = "展示所有限流类型、算法和配置方式")
public class RateLimitController {

    // ==================== 1. 限流维度演示 ====================

    /**
     * 1.1 全局限流 - 所有请求共享限流计数器
     */
    @Operation(summary = "1.1 全局限流", description = "所有请求每秒最多 10 个，共享计数器")
    @GetMapping("/dimension/default")
    @RateLimit(
        limitType = RateLimit.LimitType.DEFAULT,
        qps = 10,
        message = "系统繁忙，请稍后再试"
    )
    public Map<String, Object> defaultLimit() {
        return createResult("全局限流", "所有请求共享计数器");
    }

    /**
     * 1.2 IP 限流 - 每个 IP 独立计数
     */
    @Operation(summary = "1.2 IP限流", description = "每个 IP 每秒最多 5 个请求")
    @GetMapping("/dimension/ip")
    @RateLimit(
        limitType = RateLimit.LimitType.IP,
        qps = 5,
        message = "您的 IP 请求过于频繁"
    )
    public Map<String, Object> ipLimit(HttpServletRequest request) {
        Map<String, Object> result = createResult("IP限流", "每个 IP 独立计数");
        result.put("yourIp", getClientIp(request));
        return result;
    }

    /**
     * 1.3 用户限流 - 每个用户独立计数（需配合登录）
     */
    @Operation(summary = "1.3 用户限流", description = "每个用户每秒最多 3 个请求，从 X-User-Id Header 获取用户标识")
    @GetMapping("/dimension/user")
    @RateLimit(
        limitType = RateLimit.LimitType.USER,
        qps = 3,
        message = "您的账号请求过于频繁"
    )
    public Map<String, Object> userLimit(@RequestHeader(value = "X-User-Id", defaultValue = "anonymous") String userId) {
        Map<String, Object> result = createResult("用户限流", "每个用户独立计数");
        result.put("userId", userId);
        return result;
    }

    /**
     * 1.4 接口限流 - 按接口路径限流
     */
    @Operation(summary = "1.4 接口限流", description = "该接口每秒最多 20 个请求")
    @GetMapping("/dimension/api")
    @RateLimit(
        limitType = RateLimit.LimitType.API,
        qps = 20,
        message = "该接口请求过于频繁"
    )
    public Map<String, Object> apiLimit() {
        return createResult("接口限流", "按接口路径限流");
    }

    // ==================== 2. 限流算法演示 ====================

    /**
     * 2.1 令牌桶算法 - 允许突发流量
     */
    @Operation(summary = "2.1 令牌桶算法", description = "令牌桶算法，容量 50，每秒补充 10 个，允许突发")
    @GetMapping("/algorithm/token-bucket")
    @RateLimit(
        algorithm = RateLimit.Algorithm.TOKEN_BUCKET,
        qps = 10,
        capacity = 50,
        message = "令牌桶限流触发"
    )
    public Map<String, Object> tokenBucket() {
        return createResult("令牌桶算法", "容量 50，每秒补充 10 个");
    }

    /**
     * 2.2 滑动窗口算法 - 更精确，不允许突发
     */
    @Operation(summary = "2.2 滑动窗口算法", description = "滑动窗口算法，每分钟最多 100 个请求，更精确")
    @GetMapping("/algorithm/sliding-window")
    @RateLimit(
        algorithm = RateLimit.Algorithm.SLIDING_WINDOW,
        qps = 100,
        window = 1,
        windowUnit = TimeUnit.MINUTES,
        message = "滑动窗口限流触发"
    )
    public Map<String, Object> slidingWindow() {
        return createResult("滑动窗口算法", "每分钟最多 100 个请求");
    }

    // ==================== 3. 时间单位演示 ====================

    /**
     * 3.1 秒级限流
     */
    @Operation(summary = "3.1 秒级限流", description = "每秒最多 5 个请求")
    @GetMapping("/time-unit/second")
    @RateLimit(
        qps = 5,
        window = 1,
        windowUnit = TimeUnit.SECONDS,
        message = "秒级限流触发"
    )
    public Map<String, Object> secondLimit() {
        return createResult("秒级限流", "每秒最多 5 个");
    }

    /**
     * 3.2 分钟级限流
     */
    @Operation(summary = "3.2 分钟级限流", description = "每分钟最多 100 个请求")
    @GetMapping("/time-unit/minute")
    @RateLimit(
        qps = 100,
        window = 1,
        windowUnit = TimeUnit.MINUTES,
        message = "分钟级限流触发"
    )
    public Map<String, Object> minuteLimit() {
        return createResult("分钟级限流", "每分钟最多 100 个");
    }

    /**
     * 3.3 小时级限流
     */
    @Operation(summary = "3.3 小时级限流", description = "每小时最多 1000 个请求")
    @GetMapping("/time-unit/hour")
    @RateLimit(
        qps = 1000,
        window = 1,
        windowUnit = TimeUnit.HOURS,
        message = "小时级限流触发"
    )
    public Map<String, Object> hourLimit() {
        return createResult("小时级限流", "每小时最多 1000 个");
    }

    // ==================== 4. 高级特性演示 ====================

    /**
     * 4.1 带等待时间的限流
     */
    @Operation(summary = "4.1 带等待时间的限流", description = "每秒 10 个，最多等待 2 秒")
    @GetMapping("/advanced/timeout")
    @RateLimit(
        qps = 10,
        timeout = 2,
        message = "请求排队超时，请稍后再试"
    )
    public Map<String, Object> timeoutLimit() {
        return createResult("带等待时间的限流", "每秒 10 个，最多等待 2 秒");
    }

    /**
     * 4.2 组合限流 - 全局 + IP
     */
    @Operation(summary = "4.2 组合限流", description = "全局每秒 100 + 每个 IP 每秒 5")
    @GetMapping("/advanced/combined")
    @RateLimit(limitType = RateLimit.LimitType.DEFAULT, qps = 100)
    @RateLimit(limitType = RateLimit.LimitType.IP, qps = 5)
    public Map<String, Object> combinedLimit() {
        return createResult("组合限流", "全局每秒 100 + 每个 IP 每秒 5");
    }

    /**
     * 4.3 滑动窗口 + IP 限流（严格限流场景）
     */
    @Operation(summary = "4.3 滑动窗口+IP限流", description = "滑动窗口算法 + IP 维度，严格限流")
    @GetMapping("/advanced/strict")
    @RateLimit(
        limitType = RateLimit.LimitType.IP,
        algorithm = RateLimit.Algorithm.SLIDING_WINDOW,
        qps = 10,
        window = 1,
        windowUnit = TimeUnit.MINUTES,
        message = "严格限流触发"
    )
    public Map<String, Object> strictLimit() {
        return createResult("严格限流", "滑动窗口 + IP 维度");
    }

    // ==================== 5. 业务场景演示 ====================

    /**
     * 5.1 短信发送接口 - 严格限流（滑动窗口 + IP）
     */
    @Operation(summary = "5.1 短信发送", description = "短信接口：每 IP 每分钟 1 次，滑动窗口算法")
    @PostMapping("/scenario/sms")
    @RateLimit(
        limitType = RateLimit.LimitType.IP,
        algorithm = RateLimit.Algorithm.SLIDING_WINDOW,
        qps = 1,
        window = 1,
        windowUnit = TimeUnit.MINUTES,
        message = "短信发送过于频繁，请稍后再试"
    )
    public Map<String, Object> sendSms(@RequestBody Map<String, String> body) {
        Map<String, Object> result = createResult("短信发送", "每 IP 每分钟 1 次");
        result.put("phone", body.get("phone"));
        result.put("message", "短信已发送");
        return result;
    }

    /**
     * 5.2 秒杀接口 - 令牌桶 + 全局限流（允许突发）
     */
    @Operation(summary = "5.2 秒杀接口", description = "秒杀：令牌桶，容量 200，每秒补充 100")
    @PostMapping("/scenario/seckill")
    @RateLimit(
        limitType = RateLimit.LimitType.DEFAULT,
        algorithm = RateLimit.Algorithm.TOKEN_BUCKET,
        qps = 100,
        capacity = 200,
        message = "秒杀太火爆了，请稍后再试"
    )
    public Map<String, Object> seckill(@RequestBody Map<String, Object> body) {
        Map<String, Object> result = createResult("秒杀", "令牌桶，容量 200");
        result.put("productId", body.get("productId"));
        result.put("result", "抢购成功");
        return result;
    }

    /**
     * 5.3 下载接口 - 用户维度 + 小时级限流
     */
    @Operation(summary = "5.3 文件下载", description = "下载：每用户每小时 10 次")
    @GetMapping("/scenario/download")
    @RateLimit(
        limitType = RateLimit.LimitType.USER,
        qps = 10,
        window = 1,
        windowUnit = TimeUnit.HOURS,
        message = "今日下载次数已用完"
    )
    public Map<String, Object> download(@RequestParam String fileId) {
        Map<String, Object> result = createResult("文件下载", "每用户每小时 10 次");
        result.put("fileId", fileId);
        result.put("url", "https://example.com/download/" + fileId);
        return result;
    }

    /**
     * 5.4 搜索接口 - API 维度 + 秒级限流
     */
    @Operation(summary = "5.4 搜索接口", description = "搜索：该接口每秒 50 次")
    @GetMapping("/scenario/search")
    @RateLimit(
        limitType = RateLimit.LimitType.API,
        qps = 50,
        message = "搜索太频繁，请稍后再试"
    )
    public Map<String, Object> search(@RequestParam String keyword) {
        Map<String, Object> result = createResult("搜索", "该接口每秒 50 次");
        result.put("keyword", keyword);
        result.put("results", new String[]{"result1", "result2", "result3"});
        return result;
    }

    // ==================== 工具方法 ====================

    private Map<String, Object> createResult(String type, String description) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "请求成功");
        result.put("limitType", type);
        result.put("description", description);
        result.put("timestamp", System.currentTimeMillis());
        return result;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
