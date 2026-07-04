package com.example.smartshop.mapper;

import com.example.smartshop.entity.Role;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 角色 Mapper 接口
 */
@Mapper
@Repository
public interface RoleMapper {

    @Select("SELECT * FROM t_role")
    List<Role> selectAll();

    @Select("SELECT * FROM t_role WHERE id = #{id}")
    Role selectById(@Param("id") Long id);

    /**
     * 根据用户 ID 查询该用户的角色列表
     * 三表联查：t_role JOIN t_user_role ON role_id JOIN t_user ON user_id
     */
    @Select("SELECT r.id, r.role_name, r.role_desc FROM t_role r " +
            "INNER JOIN t_user_role ur ON r.id = ur.role_id " +
            "WHERE ur.user_id = #{userId}")
    List<Role> selectByUserId(@Param("userId") Long userId);

    @Insert("INSERT INTO t_role (role_name, role_desc) VALUES (#{roleName}, #{roleDesc})")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int insert(Role role);

    @Delete("DELETE FROM t_role WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}
