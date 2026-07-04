package com.example.smartshop.service;

import com.example.smartshop.entity.Category;

import java.util.List;

/**
 * 分类服务接口
 */
public interface CategoryService {

    List<Category> findAll();

    Category findById(Long id);

    int add(Category category);

    int update(Category category);

    int delete(Long id);
}
