package com.yulin.ecommerce.aicodehelper.controller;

import com.yulin.ecommerce.aicodehelper.ai.AiCodeHelperService;
import com.yulin.ecommerce.config.security.SecurityUtils;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import jakarta.annotation.Resource;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    @Resource
    private AiCodeHelperService aiCodeHelperService;

    @Resource
    private SecurityUtils securityUtils;

    @GetMapping("/chat")
    public Flux<ServerSentEvent<String>> chat(@RequestParam String message) {
        // 直接使用当前登录用户的 username 作为 memoryId
        String username = securityUtils.getCurrentUsername();
        if (username == null) {
            throw new RuntimeException("用户未登录");
        }
        return aiCodeHelperService.chatStream(username, message)
                .map(chunk -> ServerSentEvent.<String>builder()
                        .data(chunk)
                        .build());
    }

    @GetMapping("/test")
    public String test() {
        return "AI Controller is working!";
    }
}
