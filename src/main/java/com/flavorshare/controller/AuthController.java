package com.flavorshare.controller;

import com.flavorshare.entity.User;
import com.flavorshare.service.DuplicateUserException;
import com.flavorshare.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String showLoginForm() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new User());
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute User user, Model model, RedirectAttributes redirectAttributes) {
        try {
            userService.registerUser(user);
            redirectAttributes.addFlashAttribute("registrationSuccess", "Registration successful. Please log in.");
            return "redirect:/login";
        } catch (DuplicateUserException exception) {
            model.addAttribute("user", user);
            model.addAttribute("registrationError", exception.getMessage());
            return "auth/register";
        }
    }
}
