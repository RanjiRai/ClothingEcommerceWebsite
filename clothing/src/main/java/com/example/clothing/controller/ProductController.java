package com.example.clothing.controller;

import com.example.clothing.entity.Product;
import com.example.clothing.service.CategoryService;
import com.example.clothing.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;

    public ProductController(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    // USER: View Product List
    @GetMapping
    public String listProducts(Model model) {
        model.addAttribute("products", productService.getAllProducts());
        return "products";
    }

    // USER: View Product Detail
    @GetMapping("/{id}")
    public String productDetails(@PathVariable Long id, Model model) {
        productService.getProductById(id).ifPresent(product -> model.addAttribute("product", product));
        return "product-detail";
    }

    // ADMIN: Show Add Product Form
    @GetMapping("/admin/add")
    public String showAddProductForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.getAllCategories());
        return "add-product";
    }

    // ADMIN: Add Product (POST)
    @PostMapping("/admin/add")
    public String addProduct(@ModelAttribute Product product,
                             @RequestParam int categoryId,
                             RedirectAttributes redirectAttributes) {
        product.setCategory(categoryService.getCategoryById(categoryId));
        productService.saveProduct(product);
        redirectAttributes.addFlashAttribute("success", "Product added successfully.");
        return "redirect:/products/admin";
    }


    // ADMIN: List Products for Admin
    @GetMapping("/admin")
    public String adminProductList(Model model) {
        model.addAttribute("products", productService.getAllProducts());
        return "admin/products"; //

    }

    // ADMIN: Show Edit Product Form
    @GetMapping("/admin/edit/{id}")
    public String showEditProductForm(@PathVariable Long id, Model model) {
        Product product = productService.getProductById(id).orElseThrow(() -> new IllegalArgumentException("Invalid Product ID: " + id));
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.getAllCategories());
        return "edit-product"; // New Thymeleaf page
    }

    // ADMIN: Update Product (POST)
    @PostMapping("/admin/update/{id}")
    public String updateProduct(@PathVariable Long id, @ModelAttribute Product product, @RequestParam int categoryId, RedirectAttributes redirectAttributes) {
        product.setId(id);
        product.setCategory(categoryService.getCategoryById(categoryId));
        productService.saveProduct(product);
        redirectAttributes.addFlashAttribute("success", "Product updated successfully.");
        return "redirect:/products/admin";
    }

    // ADMIN: Delete Product
    @GetMapping("/admin/delete/{id}")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productService.deleteProductById(id);
        redirectAttributes.addFlashAttribute("success", "Product deleted successfully.");
        return "redirect:/products/admin";
    }

}
