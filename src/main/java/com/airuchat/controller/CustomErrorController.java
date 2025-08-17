package com.airuchat.controller;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpServletRequest;

@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Integer statusCode = (Integer) request.getAttribute("jakarta.servlet.error.status_code");
        String message = switch (statusCode != null ? statusCode : 500) {
            case 413 -> "File tải lên quá lớn! Vui lòng chọn file nhỏ hơn 5MB.";
            case 404 -> "Trang bạn tìm không tồn tại!";
            case 500 -> "Đã có lỗi xảy ra trên server!";
            default -> "Lỗi không xác định!";
        };
        model.addAttribute("errorMessage", message);
        model.addAttribute("statusCode", statusCode != null ? statusCode : 500);
        return "error";
    }
}