package com.example.smartshop.controller;

import com.example.smartshop.entity.Product;
import com.example.smartshop.service.CategoryService;
import com.example.smartshop.service.ProductService;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

/**
 * 商品控制器（阶段三升级版）
 * 支持：动态多条件搜索 + PageHelper 物理分页
 */
@Controller
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductService productService;
    @Autowired
    private CategoryService categoryService;

    /**
     * 商品列表（分页 + 动态条件查询）
     * 参数通过 @RequestParam 接收，设置默认值
     */
    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "1") int pageNum,
                       @RequestParam(defaultValue = "8") int pageSize,
                       @RequestParam(required = false) String name,
                       @RequestParam(required = false) Long categoryId,
                       @RequestParam(required = false) BigDecimal minPrice,
                       @RequestParam(required = false) BigDecimal maxPrice,
                       Model model) {

        // 执行分页查询
        PageInfo<Product> pageInfo = productService.findByPage(
                pageNum, pageSize, name, categoryId, minPrice, maxPrice);

        // 回传数据到页面
        model.addAttribute("pageInfo", pageInfo);
        model.addAttribute("productList", pageInfo.getList());
        model.addAttribute("categoryList", categoryService.findAll());

        // 回传查询条件（用于表单回填和翻页保持参数）
        model.addAttribute("name", name);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);

        return "product/list";
    }

    /** 新增页面 */
    @GetMapping("/addPage")
    public String addPage(Model model) {
        model.addAttribute("categoryList", categoryService.findAll());
        model.addAttribute("product", new Product());
        return "product/form";
    }

    /** 编辑页面 */
    @GetMapping("/editPage/{id}")
    public String editPage(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.findById(id));
        model.addAttribute("categoryList", categoryService.findAll());
        return "product/form";
    }

    /** 保存 */
    @PostMapping("/save")
    public String save(Product product, RedirectAttributes ra) {
        if (product.getId() == null) {
            productService.add(product);
        } else {
            productService.update(product);
        }
        ra.addFlashAttribute("msg", "操作成功！");
        return "redirect:/product/list";
    }

    /** 删除 */
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        productService.delete(id);
        ra.addFlashAttribute("msg", "删除成功！");
        return "redirect:/product/list";
    }
}
