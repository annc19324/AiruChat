package com.airuchat.controller;

import com.airuchat.model.User;
import com.airuchat.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Controller
public class ProfileController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/profile/edit")
    public String showEditProfilePage(Model model, Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName());
        if (user == null) {
            model.addAttribute("errorMessage", "Không tìm thấy người dùng!");
            return "error";
        }
        model.addAttribute("user", user);
        return "edit-profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@RequestParam String username,
                                @RequestParam String name,
                                @RequestParam("avatar") MultipartFile avatar,
                                Authentication authentication,
                                Model model) {
        User user = userRepository.findByUsername(authentication.getName());
        if (user == null) {
            model.addAttribute("errorMessage", "Không tìm thấy người dùng!");
            return "error";
        }
        if (!username.equals(user.getUsername()) && userRepository.existsByUsername(username)) {
            model.addAttribute("error", "Tên người dùng đã tồn tại!");
            model.addAttribute("user", user);
            return "edit-profile";
        }

        user.setUsername(username);
        user.setName(name);

        if (!avatar.isEmpty()) {
            System.out.println("Uploading file: " + avatar.getOriginalFilename() + ", Size: " + avatar.getSize() + " bytes");
            if (avatar.getSize() > 5 * 1024 * 1024) {
                System.out.println("File too large: " + avatar.getSize());
                model.addAttribute("error", "Ảnh quá lớn, tối đa 5MB");
                model.addAttribute("user", user);
                return "edit-profile";
            }
            try {
                String uploadDir = "target/classes/static/uploads/";
                String fileName = UUID.randomUUID() + "_" + avatar.getOriginalFilename();
                Path path = Paths.get(uploadDir + fileName);
                Files.createDirectories(path.getParent());
                Files.write(path, avatar.getBytes());
                String avatarPath = "/uploads/" + fileName;
                System.out.println("Saved avatar at: " + path.toAbsolutePath());
                user.setAvatar(avatarPath);
            } catch (IOException e) {
                System.err.println("Error uploading avatar: " + e.getMessage());
                model.addAttribute("error", "Lỗi khi tải ảnh lên: " + e.getMessage());
                model.addAttribute("user", user);
                return "edit-profile";
            }
        }
        userRepository.save(user);
        model.addAttribute("success", "Cập nhật hồ sơ thành công");
        model.addAttribute("user", user);
        return "redirect:/";
    }

    @GetMapping("/profile/change-password")
    public String showChangePasswordPage(Model model, Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName());
        if (user == null) {
            model.addAttribute("errorMessage", "Không tìm thấy người dùng!");
            return "error";
        }
        model.addAttribute("user", user);
        return "change-password";
    }

    @PostMapping("/profile/change-password")
    public String changePassword(@RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 Authentication authentication,
                                 Model model) {
        User user = userRepository.findByUsername(authentication.getName());
        if (user == null) {
            model.addAttribute("errorMessage", "Không tìm thấy người dùng!");
            return "error";
        }
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            model.addAttribute("error", "Mật khẩu hiện tại không đúng");
            model.addAttribute("user", user);
            return "change-password";
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        model.addAttribute("success", "Đổi mật khẩu thành công");
        model.addAttribute("user", user);
        return "change-password";
    }
}