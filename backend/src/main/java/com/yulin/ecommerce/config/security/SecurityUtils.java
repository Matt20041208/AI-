package com.yulin.ecommerce.config.security;

import com.yulin.ecommerce.user.entity.User;
import com.yulin.ecommerce.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class SecurityUtils {

    @Autowired
    private UserService userService;

    /**
     * 获取当前登录用户的用户名
     */
    public String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof UserDetails) {
            return ((UserDetails) principal).getUsername();
        }
        // 处理匿名用户的情况
        if (principal instanceof String && "anonymousUser".equals(principal)) {
            return null;
        }
        return principal.toString();
    }

    /**
     * 获取当前登录用户的完整信息
     */
    public Optional<User> getCurrentUser() {
        String username = getCurrentUsername();
        if (username == null) {
            return Optional.empty();
        }
        return userService.getByUsername(username);
    }

    /**
     * 获取当前登录用户的ID
     */
    public Long getCurrentUserId() {
        Optional<User> userOptional = getCurrentUser();
        return userOptional.map(User::getId).orElse(1L); // 默认返回1，保持向后兼容
    }
}
