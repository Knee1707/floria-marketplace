package com.starshop.service.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/** Gửi email OTP. @owner: TV1 (dùng chung cho đăng ký & quên mật khẩu). */
@Slf4j
@Service
public class MailService {

    private final JavaMailSender mailSender;
    private final String mailUser;

    public MailService(JavaMailSender mailSender,
                       @Value("${spring.mail.username:}") String mailUser) {
        this.mailSender = mailSender;
        this.mailUser = mailUser;
    }

    /**
     * Chế độ demo: khi máy local CHƯA cấu hình tài khoản email thật
     * (MAIL_USER/MAIL_APP_PASSWORD), ta KHÔNG gọi SMTP (sẽ "Authentication failed"),
     * mà chỉ ghi log mã OTP để tài khoản vẫn đăng ký được.
     */
    public boolean isDemoMode() {
        return mailUser == null || mailUser.isBlank()
                || mailUser.startsWith("your-") || mailUser.contains("your-email");
    }

    public void sendOtp(String to, String code) {
        if (isDemoMode()) {
            log.info("[Mail Demo Mode] Chưa cấu hình MAIL_USER/MAIL_APP_PASSWORD -> không gửi SMTP. "
                    + "OTP cho {} là: {}", to, code);
            return;
        }
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(to);
            msg.setSubject("[StarShop] Mã xác thực OTP của bạn");
            msg.setText("Mã OTP của bạn là: " + code + "\nMã có hiệu lực trong 5 phút.");
            mailSender.send(msg);
        } catch (Exception ex) {
            // Không để lỗi gửi mail làm hỏng luồng đăng ký; ghi log OTP để vẫn kích hoạt được.
            log.warn("[Mail] Gửi OTP tới {} thất bại ({}). OTP (dự phòng) = {}", to, ex.getMessage(), code);
        }
    }
}
