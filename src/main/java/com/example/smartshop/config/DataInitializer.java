package com.example.smartshop.config;

import com.example.smartshop.entity.User;
import com.example.smartshop.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 数据初始化器
 * 项目启动时自动重置测试账号密码为正确的 BCrypt 加密值
 * 解决 "用户名或密码错误" 问题
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        log.info("🔧 [DataInitializer] 开始检查并重置测试账号密码...");

        resetPassword("admin", "123456");
        resetPassword("user", "123456");
        resetPassword("zhangsan", "123456");

        log.info("✅ [DataInitializer] 测试账号密码已重置为 BCrypt 加密值");
        log.info("   测试账号：admin / 123456（管理员）");
        log.info("   测试账号：user  / 123456（普通用户）");
    }

    /** 重置指定用户的密码 */
    private void resetPassword(String username, String rawPassword) {
        User user = userMapper.selectByUsername(username);
        if (user != null) {
            String encoded = passwordEncoder.encode(rawPassword);
            user.setPassword(encoded);
            userMapper.update(user);
            log.info("   ✅ 用户 {} 密码已重置", username);
        } else {
            log.warn("   ⚠️ 用户 {} 不存在，跳过", username);
        }
    }
}
