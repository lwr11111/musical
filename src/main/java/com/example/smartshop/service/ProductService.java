package com.example.smartshop.service;

import com.example.smartshop.entity.Product;
import com.github.pagehelper.PageInfo;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商品服务接口
 */
public interface ProductService {

    /** 查询所有商品（含分类名称） */
    List<Product> findAll();

    /** 根据 ID 查询（含分类名称） */
    Product findById(Long id);

    /** 新增 */
    int add(Product product);

    /** 更新 */
    int update(Product product);

    /** 删除 */
    int delete(Long id);

    /**
     * 动态多条件分页查询（阶段三集成 PageHelper）
     * @param pageNum    当前页码
     * @param pageSize   每页条数
     * @param name       商品名称（模糊）
     * @param categoryId 分类ID
     * @param minPrice   最低价格
     * @param maxPrice   最高价格
     * @return PageInfo 分页结果
     */
    PageInfo<Product> findByPage(int pageNum, int pageSize,
                                  String name, Long categoryId,
                                  BigDecimal minPrice, BigDecimal maxPrice);
}
