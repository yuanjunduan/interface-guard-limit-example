package com.example.demo.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * YAML 配置限流演示控制器
 * 这些接口没有 @RateLimit 注解，限流通过 application.yml 配置
 */
@RestController
@RequestMapping("/api/yaml")
@Tag(name = "YAML配置限流演示", description = "通过 YAML 配置实现限流，无需注解")
public class YamlRateLimitController {

    /**
     * 6.1 短信发送 - YAML 配置限流
     * 配置：每 IP 每分钟 1 次
     */
    @Operation(
        summary = "6.1 YAML配置：短信发送",
        description = "通过 YAML 配置限流：每 IP 每分钟 1 次，无注解"
    )
    @PostMapping("/sms/send")
    public Map<String, Object> sendSms(@RequestBody Map<String, String> body) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "短信已发送");
        result.put("type", "YAML配置限流");
        result.put("config", "每 IP 每分钟 1 次");
        result.put("phone", body.get("phone"));
        return result;
    }

    /**
     * 6.2 用户登录 - YAML 配置限流
     * 配置：每 IP 每分钟 5 次，滑动窗口算法
     */
    @Operation(
        summary = "6.2 YAML配置：用户登录",
        description = "通过 YAML 配置限流：每 IP 每分钟 5 次，滑动窗口算法，无注解"
    )
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> body) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "登录成功");
        result.put("type", "YAML配置限流");
        result.put("config", "每 IP 每分钟 5 次，滑动窗口");
        result.put("username", body.get("username"));
        return result;
    }

    /**
     * 6.3 文件上传 - YAML 配置限流
     * 配置：每用户每小时 10 次
     */
    @Operation(
        summary = "6.3 YAML配置：文件上传",
        description = "通过 YAML 配置限流：每用户每小时 10 次，无注解"
    )
    @PostMapping("/upload")
    public Map<String, Object> upload(@RequestParam String filename) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "文件上传成功");
        result.put("type", "YAML配置限流");
        result.put("config", "每用户每小时 10 次");
        result.put("filename", filename);
        result.put("url", "https://example.com/files/" + filename);
        return result;
    }
}
