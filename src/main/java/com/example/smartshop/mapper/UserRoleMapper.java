package com.example.smartshop.mapper;

import com.example.smartshop.entity.UserRole;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 用户-角色关联 Mapper 接口
 */
@Mapper
@Repository
public interface UserRoleMapper {

    /** 查询某用户的所有角色关联 */
    @Select("SELECT * FROM t_user_role WHERE user_id = #{userId}")
    List<UserRole> selectByUserId(@Param("userId") Long userId);

    /** 新增关联 */
    @Insert("INSERT INTO t_user_role (user_id, role_id) VALUES (#{userId}, #{roleId})")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int insert(UserRole userRole);

    /** 删除某用户的所有角色关联 */
    @Delete("DELETE FROM t_user_role WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);

    /** 删除指定关联 */
    @Delete("DELETE FROM t_user_role WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}
