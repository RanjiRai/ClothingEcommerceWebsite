package com.example.clothing.controller;

import com.example.clothing.entity.User;
import com.example.clothing.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;


@Controller
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute("user") User user) {
        userService.registerUser(user);
        return "redirect:/login";
    }

    // One-time setup to create an admin user via URL
    @GetMapping("/setup-admin")
    public String setupAdmin(@RequestParam String email,
                             @RequestParam String username,
                             @RequestParam String password) {
        userService.createAdminUser(email, username, password);
        return "redirect:/login?message=Admin+user+created+successfully";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/home")
    public String homePage() {
        return "home"; // this maps to home.html
    }

    @GetMapping("/profile")
    public String profilePage(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName(); // Spring Security stores email/username here

        User user = userService.findByEmail(email);
        model.addAttribute("user", user);

        return "profile";
    }
}
