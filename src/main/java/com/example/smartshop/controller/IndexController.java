package com.example.smartshop.controller;

import com.example.smartshop.service.CategoryService;
import com.example.smartshop.service.ProductService;
import com.example.smartshop.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 首页控制器
 * 处理根路径 / 和欢迎页 /welcome
 */
@Controller
public class IndexController {

    private static final Logger log = LoggerFactory.getLogger(IndexController.class);

    @Autowired
    private ProductService productService;
    @Autowired
    private CategoryService categoryService;
    @Autowired
    private UserService userService;

    /** 访问根路径 → 重定向到主框架页面 */
    @GetMapping("/")
    public String root() {
        return "redirect:/index";
    }

    /** 主框架页面（顶部+左侧+iframe）*/
    @GetMapping("/index")
    public String index() {
        return "Index";
    }

    /** iframe 默认加载的欢迎页（含统计数据，容错处理）*/
    @GetMapping("/welcome")
    public String welcome(Model model) {
        int productCount = 0;
        int categoryCount = 0;
        int userCount = 0;

        try {
            productCount = productService.findAll().size();
        } catch (Exception e) {
            log.error("查询商品数量失败：{}", e.getMessage());
        }

        try {
            categoryCount = categoryService.findAll().size();
        } catch (Exception e) {
            log.error("查询分类数量失败：{}", e.getMessage());
        }

        try {
            userCount = userService.findAll().size();
        } catch (Exception e) {
            log.error("查询用户数量失败：{}", e.getMessage());
        }

        model.addAttribute("productCount", productCount);
        model.addAttribute("categoryCount", categoryCount);
        model.addAttribute("userCount", userCount);
        return "Welcome";
    }
}
