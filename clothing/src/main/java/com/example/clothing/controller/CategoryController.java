package com.example.clothing.controller;

import com.example.clothing.entity.Category;
import com.example.clothing.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public String listCategories(Model model) {
        model.addAttribute("categories", categoryService.getAllCategories());
        return "admin/categories";
    }

    @PostMapping("/add")
    public String addCategory(@RequestParam String categoryname, RedirectAttributes redirectAttributes) {
        categoryService.addCategory(categoryname);
        redirectAttributes.addFlashAttribute("success", "Category added successfully.");
        return "redirect:/admin/categories";
    }
}
