package com.example.smartshop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 认证相关控制器
 * 处理登录页面和 403 无权限页面
 */
@Controller
public class LoginController {

    /** 自定义登录页 */
    @GetMapping("/login")
    public String loginPage() {
        return "Login";
    }

    /** 403 无权限页面 */
    @GetMapping("/403")
    public String accessDenied() {
        return "403";
    }
}
