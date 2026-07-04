package com.example.smartshop.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security 完整配置（阶段四）
 * 功能：
 *   1. 自定义登录页 /login（Login.html）
 *   2. 基于角色的 URL 权限拦截
 *   3. 403 无权限页面
 *   4. BCrypt 密码加密
 *   5. iframe 同源策略（支持伪单页架构）
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /** BCrypt 密码编码器 */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // ========== URL 权限拦截 ==========
            .authorizeRequests()
                // 静态资源和登录页面放行
                .antMatchers("/login", "/css/**", "/js/**", "/images/**").permitAll()
                // 用户管理 → 仅管理员
                .antMatchers("/user/**").hasRole("admin")
                // 分类管理（增删改）→ 仅管理员；列表查看登录即可
                .antMatchers("/category/addPage", "/category/editPage/**",
                             "/category/save", "/category/delete/**").hasRole("admin")
                .antMatchers("/category/list").authenticated()
                // 商品管理（增删改）→ 仅管理员
                .antMatchers("/product/addPage", "/product/editPage/**",
                             "/product/save", "/product/delete/**").hasRole("admin")
                // 商品列表和对所有人可见的页面 → 登录即可
                .antMatchers("/product/list", "/welcome", "/", "/index").authenticated()
                // 其他所有请求需要认证
                .anyRequest().authenticated()
            .and()
            // ========== 表单登录 ==========
            .formLogin()
                .loginPage("/login")               // 自定义登录页面
                .loginProcessingUrl("/login")       // 登录表单提交地址
                .defaultSuccessUrl("/index", true)  // 登录成功后跳转到主框架
                .failureUrl("/login?error")         // 登录失败跳转
                .permitAll()
            .and()
            // ========== 退出登录 ==========
            .logout()
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .permitAll()
            .and()
            // ========== 异常处理 ==========
            .exceptionHandling()
                .accessDeniedPage("/403")           // 无权限时跳转 403 页面
            .and()
            // ========== CSRF（开发阶段关闭，生产建议开启并配合 Token）==========
            .csrf().disable()
            // ========== 允许 iframe 同源嵌入（伪单页架构必需）==========
            .headers().frameOptions().sameOrigin();

        return http.build();
    }
}
