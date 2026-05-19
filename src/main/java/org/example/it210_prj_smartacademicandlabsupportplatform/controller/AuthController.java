package org.example.it210_prj_smartacademicandlabsupportplatform.controller;

import org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.Role;
import org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.User;
import org.example.it210_prj_smartacademicandlabsupportplatform.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Sử dụng Constructor Injection chuẩn theo style của bạn
    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // 1. trang Đăng nhập
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    // 2.trang Đăng ký
    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        return "register"; // Trỏ đến file templates/register.html
    }

    // 3. Đăng ký Sinh viên
    @PostMapping("/register/save")
    public String registerSave(@ModelAttribute("user") User user, RedirectAttributes ra) {
        // Kiểm tra xem email đã được đăng ký chưa
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            ra.addFlashAttribute("error", "Email này đã được sử dụng trong hệ thống!");
            return "redirect:/auth/register";
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        user.setRole(Role.STUDENT);

        userRepository.save(user);
        ra.addFlashAttribute("success", "Đăng ký tài khoản thành công! Vui lòng đăng nhập.");
        return "redirect:/auth/login";
    }

    // 4. Hiển thị trang báo lỗi không đủ quyền truy cập (CORE-02)
    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied"; // Trỏ đến file templates/access-denied.html
    }
}