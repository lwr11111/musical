package com.example.smartshop.controller;

import com.example.smartshop.entity.Category;
import com.example.smartshop.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 分类控制器
 */
@Controller
@RequestMapping("/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /** 分类列表 */
    @GetMapping("/list")
    public String list(Model model) {
        model.addAttribute("categoryList", categoryService.findAll());
        return "category/list";
    }

    /** 新增页面 */
    @GetMapping("/addPage")
    public String addPage() {
        return "category/form";
    }

    /** 编辑页面 */
    @GetMapping("/editPage/{id}")
    public String editPage(@PathVariable Long id, Model model) {
        model.addAttribute("category", categoryService.findById(id));
        return "category/form";
    }

    /** 保存 */
    @PostMapping("/save")
    public String save(Category category, RedirectAttributes ra) {
        if (category.getId() == null) {
            categoryService.add(category);
        } else {
            categoryService.update(category);
        }
        ra.addFlashAttribute("msg", "操作成功！");
        return "redirect:/category/list";
    }

    /** 删除 */
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        categoryService.delete(id);
        ra.addFlashAttribute("msg", "删除成功！");
        return "redirect:/category/list";
    }
}
