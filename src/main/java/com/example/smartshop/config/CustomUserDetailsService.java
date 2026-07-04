package com.example.smartshop.config;

import com.example.smartshop.entity.Role;
import com.example.smartshop.entity.User;
import com.example.smartshop.mapper.RoleMapper;
import com.example.smartshop.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 自定义用户详情服务
 * 从 t_user 表查用户，从 t_user_role + t_role 查角色，
 * 组装为 Spring Security 的 UserDetails 对象
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private RoleMapper roleMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 1. 查询用户
        User user = userMapper.selectByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在：" + username);
        }
        // 2. 查询该用户的角色列表
        List<Role> roles = roleMapper.selectByUserId(user.getId());
        user.setRoles(roles);
        // 3. 返回 UserDetails（User 已实现该接口）
        return user;
    }
}
