package com.example.smartshop.mapper;

import com.example.smartshop.entity.User;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 用户 Mapper 接口
 * @Mapper  + @Repository 双重保障，消除 IDEA "No beans" 警告
 */
@Mapper
@Repository
public interface UserMapper {

    /** 查询全部用户 */
    @Select("SELECT * FROM t_user ORDER BY create_time DESC")
    List<User> selectAll();

    /** 根据 ID 查询 */
    @Select("SELECT * FROM t_user WHERE id = #{id}")
    User selectById(@Param("id") Long id);

    /** 根据用户名查询（Spring Security 登录验证用） */
    @Select("SELECT * FROM t_user WHERE username = #{username}")
    User selectByUsername(@Param("username") String username);

    /** 新增用户 */
    @Insert("INSERT INTO t_user (username, password, email, phone, status) " +
            "VALUES (#{username}, #{password}, #{email}, #{phone}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int insert(User user);

    /** 更新用户 */
    @Update("UPDATE t_user SET username=#{username}, password=#{password}, " +
            "email=#{email}, phone=#{phone}, status=#{status} WHERE id=#{id}")
    int update(User user);

    /** 删除用户 */
    @Delete("DELETE FROM t_user WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}
