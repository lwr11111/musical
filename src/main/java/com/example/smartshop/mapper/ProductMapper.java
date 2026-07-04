package com.example.smartshop.mapper;

import com.example.smartshop.entity.Product;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 商品 Mapper 接口
 * 包含多表联查（商品 JOIN 分类）的 @Select 注解 SQL
 * 动态条件查询 findByCondition 在 XML 中实现（阶段三）
 */
@Mapper
@Repository
public interface ProductMapper {

    /**
     * 查询全部商品，LEFT JOIN 分类表获取分类名称
     * 使用 @Results 映射 categoryName 字段
     */
    @Select("SELECT p.id, p.name, p.price, p.stock, p.category_id, " +
            "p.description, p.image, p.create_time, p.update_time, " +
            "c.name AS category_name " +
            "FROM product p LEFT JOIN category c ON p.category_id = c.id " +
            "ORDER BY p.create_time DESC")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "name", column = "name"),
            @Result(property = "price", column = "price"),
            @Result(property = "stock", column = "stock"),
            @Result(property = "categoryId", column = "category_id"),
            @Result(property = "description", column = "description"),
            @Result(property = "image", column = "image"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time"),
            @Result(property = "categoryName", column = "category_name")
    })
    List<Product> selectAllWithCategory();

    /**
     * 根据 ID 查询商品（含分类名称）
     */
    @Select("SELECT p.id, p.name, p.price, p.stock, p.category_id, " +
            "p.description, p.image, p.create_time, p.update_time, " +
            "c.name AS category_name " +
            "FROM product p LEFT JOIN category c ON p.category_id = c.id " +
            "WHERE p.id = #{id}")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "name", column = "name"),
            @Result(property = "price", column = "price"),
            @Result(property = "stock", column = "stock"),
            @Result(property = "categoryId", column = "category_id"),
            @Result(property = "description", column = "description"),
            @Result(property = "image", column = "image"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time"),
            @Result(property = "categoryName", column = "category_name")
    })
    Product selectByIdWithCategory(@Param("id") Long id);

    /** 简单查询（不含联表，用于更新时回显） */
    @Select("SELECT * FROM product WHERE id = #{id}")
    Product selectById(@Param("id") Long id);

    /** 新增商品 */
    @Insert("INSERT INTO product (name, price, stock, category_id, description, image) " +
            "VALUES (#{name}, #{price}, #{stock}, #{categoryId}, #{description}, #{image})")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int insert(Product product);

    /** 更新商品 */
    @Update("UPDATE product SET name=#{name}, price=#{price}, stock=#{stock}, " +
            "category_id=#{categoryId}, description=#{description}, image=#{image} " +
            "WHERE id=#{id}")
    int update(Product product);

    /** 删除商品 */
    @Delete("DELETE FROM product WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    /** 查询所有商品（不含分类名称，基础查询） */
    @Select("SELECT * FROM product ORDER BY create_time DESC")
    List<Product> selectAll();

    /**
     * 动态多条件查询（阶段三在 XML 中实现）
     * XML 路径：resources/mapper/ProductMapper.xml
     */
    List<Product> findByCondition(@Param("name") String name,
                                  @Param("categoryId") Long categoryId,
                                  @Param("minPrice") java.math.BigDecimal minPrice,
                                  @Param("maxPrice") java.math.BigDecimal maxPrice);
}
