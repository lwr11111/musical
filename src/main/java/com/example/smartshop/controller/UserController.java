package com.example.smartshop.controller;

import com.example.smartshop.entity.User;
import com.example.smartshop.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 用户控制器
 */
@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    /** 用户列表页面 */
    @GetMapping("/list")
    public String list(Model model) {
        model.addAttribute("userList", userService.findAll());
        return "user/list";
    }

    /** 新增页面 */
    @GetMapping("/addPage")
    public String addPage() {
        return "user/form";
    }

    /** 编辑页面（回显） */
    @GetMapping("/editPage/{id}")
    public String editPage(@PathVariable Long id, Model model) {
        model.addAttribute("user", userService.findById(id));
        return "user/form";
    }

    /** 保存（新增/更新） */
    @PostMapping("/save")
    public String save(User user, RedirectAttributes ra) {
        if (user.getId() == null) {
            userService.add(user);
        } else {
            userService.update(user);
        }
        ra.addFlashAttribute("msg", "操作成功！");
        return "redirect:/user/list";
    }

    /** 删除 */
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        userService.delete(id);
        ra.addFlashAttribute("msg", "删除成功！");
        return "redirect:/user/list";
    }
}
