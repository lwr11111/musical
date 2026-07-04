package com.example.smartshop.service;

import com.example.smartshop.entity.User;

import java.util.List;

/**
 * 用户服务接口
 */
public interface UserService {

    /** 查询所有用户 */
    List<User> findAll();

    /** 根据 ID 查询 */
    User findById(Long id);

    /** 根据用户名查询 */
    User findByUsername(String username);

    /** 新增用户 */
    int add(User user);

    /** 更新用户 */
    int update(User user);

    /** 删除用户 */
    int delete(Long id);
}
