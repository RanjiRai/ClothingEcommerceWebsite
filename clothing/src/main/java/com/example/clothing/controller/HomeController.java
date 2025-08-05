package com.example.clothing.controller;

import com.example.clothing.entity.Cart;
import com.example.clothing.entity.CartItem;
import com.example.clothing.service.CategoryService;
import com.example.clothing.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import jakarta.servlet.http.HttpSession;
import java.util.List;

@Controller
public class HomeController {

    private final CategoryService categoryService;
    private final ProductService productService;

    public HomeController(CategoryService categoryService, ProductService productService) {
        this.categoryService = categoryService;
        this.productService = productService;
    }

    @GetMapping("/")
    public String home(Model model, HttpSession session) {
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("products", productService.getAllProducts());

        Cart cart = (Cart) session.getAttribute("cart");
        int cartItemCount = (cart != null && cart.getItems() != null) ? cart.getItems().size() : 0;

        model.addAttribute("cartItemCount", cartItemCount);

        return "home";
    }

    @GetMapping("/category/{id}")
    public String productsByCategory(@PathVariable int id, Model model) {
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("products", productService.getProductsByCategoryId(id));
        return "home";
    }
}
