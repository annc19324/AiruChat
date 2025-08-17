package com.airuchat.controller;

import com.airuchat.model.User;
import com.airuchat.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Displays the registration form if not authenticated
    @GetMapping("/register")
    public String showRegisterPage(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            return "redirect:/"; // Redirect to index if already logged in
        }
        return "register";
    }

    // Handles user registration
    @PostMapping("/register")
    public String registerUser(@RequestParam String username, @RequestParam String name, @RequestParam String password,
            Model model, RedirectAttributes redirectAttributes) {

        if (!username.matches("^[a-zA-Z0-9._]{6,20}$")) {
            model.addAttribute("error",
                    "Tên người dùng chỉ được chứa chữ cái, số và dấu chấm, dấu gạch dưới, từ 6 đến 20 ký tự.");
            return "register";
        }

        if (!name.matches("^[a-zA-Z0-9\\s]{2,50}$")) {
            model.addAttribute("error", "Tên hiển thị chỉ được chứa chữ cái, số và khoảng trắng, từ 2 đến 50 ký tự.");
            return "register";
        }
        if (!password.matches("^[a-zA-Z0-9@#$%^&+=]{6,20}$")) {
            model.addAttribute("error",
                    "Mật khẩu chỉ được chứa chữ cái, số và các ký tự đặc biệt @#$%^&+=, từ 6 đến 20 ký tự.");
            return "register";
        }
        // Check if username already exists
        if (userRepository.findByUsername(username) != null) {
            model.addAttribute("error", "Tên người dùng đã tồn tại, vui lòng nhập tên người dùng khác!");
            return "register";
        }
        // Create and save new user
        User user = new User();
        user.setUsername(username);
        user.setName(name);
        user.setPassword(passwordEncoder.encode(password));
        user.setAvatar("/images/default-avatar.png");
        userRepository.save(user);
        System.out.println("User registered: " + username); // Log for debugging
        // Add success message to redirect
        redirectAttributes.addFlashAttribute("success", "Đăng ký tài khoản thành công! Vui lòng đăng nhập.");
        return "redirect:/login";
    }

    // Displays the login form if not authenticated
    @GetMapping("/login")
    public String showLoginPage(Authentication authentication, Model model,
            @RequestParam(name = "success", required = false) String success) {
        if (authentication != null && authentication.isAuthenticated()) {
            return "redirect:/home";
        }
        if (success != null) {
            model.addAttribute("success", success);
        }
        return "login";
    }
}