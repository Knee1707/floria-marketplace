package com.starshop.controller.auth;

import com.starshop.dto.request.RegisterRequest;
import com.starshop.service.auth.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

/**
 * Đăng nhập / Đăng ký / Kích hoạt OTP (D2). @owner: TV1.
 * Đăng nhập/đăng xuất do Spring Security xử lý (xem SecurityConfig).
 */
@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    /** Trang chọn luồng đăng ký: Khách hàng hoặc Người bán. */
    @GetMapping("/register")
    public String registerChoice() {
        return "auth/register-choice";
    }

    /** Luồng đăng ký Khách hàng (USER) — trang riêng. */
    @GetMapping("/register/customer")
    public String registerCustomer(Model model) {
        RegisterRequest form = new RegisterRequest();
        form.setAccountType("USER");
        model.addAttribute("form", form);
        return "auth/register-customer";
    }

    /** Luồng đăng ký Người bán (VENDOR) — trang riêng. */
    @GetMapping("/register/seller")
    public String registerSeller(Model model) {
        RegisterRequest form = new RegisterRequest();
        form.setAccountType("VENDOR");
        model.addAttribute("form", form);
        return "auth/register-seller";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterRequest form,
                           BindingResult binding, Model model) {
        String formView = form.isVendor() ? "auth/register-seller" : "auth/register-customer";
        if (binding.hasErrors()) return formView;
        String demoOtp;
        try {
            demoOtp = authService.register(form);
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return formView;
        }
        model.addAttribute("email", form.getEmail());
        if (demoOtp != null) model.addAttribute("demoOtp", demoOtp); // chế độ demo: hiện OTP ngay
        return "auth/verify-otp";
    }

    @PostMapping("/verify")
    public String verify(@RequestParam String email, @RequestParam String otp, Model model) {
        if (authService.activate(email, otp)) {
            return "redirect:/auth/login?activated";
        }
        model.addAttribute("email", email);
        model.addAttribute("error", "OTP không đúng hoặc đã hết hạn");
        return "auth/verify-otp";
    }

    // ===== F2.4 Quên mật khẩu =====
    @GetMapping("/forgot")
    public String forgotPage() {
        return "auth/forgot";
    }

    @PostMapping("/forgot")
    public String forgot(@RequestParam String email, Model model) {
        String demoOtp = authService.requestPasswordReset(email);
        model.addAttribute("email", email);
        if (demoOtp != null) model.addAttribute("demoOtp", demoOtp); // chế độ demo: hiện OTP ngay
        return "auth/reset"; // luôn sang bước nhập OTP (không tiết lộ email có tồn tại hay không)
    }

    @PostMapping("/reset")
    public String reset(@RequestParam String email, @RequestParam String otp,
                        @RequestParam String newPassword, Model model) {
        if (authService.resetPassword(email, otp, newPassword)) {
            return "redirect:/auth/login?reset";
        }
        model.addAttribute("email", email);
        model.addAttribute("error", "OTP không đúng hoặc đã hết hạn");
        return "auth/reset";
    }
}
