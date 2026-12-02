package com.starshop.service.auth;

import com.starshop.domain.Store;
import com.starshop.domain.User;
import com.starshop.domain.enums.CommonEnums.OtpPurpose;
import com.starshop.domain.enums.Role;
import com.starshop.dto.request.RegisterRequest;
import com.starshop.repository.StoreRepository;
import com.starshop.repository.UserRepository;
import com.starshop.service.common.MailService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Nghiệp vụ tài khoản: đăng ký + kích hoạt OTP (F2.1, F2.2). @owner: TV1 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final StoreRepository storeRepository;
    private final PasswordEncoder passwordEncoder;
    private final OtpService otpService;
    private final MailService mailService;

    /**
     * Tạo user (chưa kích hoạt) + gửi OTP về email.
     * Hỗ trợ 2 luồng: khách mua hàng (USER) và người bán (VENDOR) — người bán mở luôn cửa hàng chờ duyệt.
     * @return mã OTP khi đang ở chế độ demo (chưa cấu hình email) để hiển thị trên trang xác thực; null nếu đã gửi email thật.
     */
    @Transactional
    public String register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail()))
            throw new IllegalArgumentException("Email đã được đăng ký");
        if (userRepository.existsByPhone(req.getPhone()))
            throw new IllegalArgumentException("Số điện thoại đã được đăng ký");

        boolean asVendor = req.isVendor();
        if (asVendor && (req.getStoreName() == null || req.getStoreName().isBlank()))
            throw new IllegalArgumentException("Vui lòng nhập tên cửa hàng để đăng ký bán hàng");

        User user = User.builder()
                .email(req.getEmail())
                .phone(req.getPhone())
                .password(passwordEncoder.encode(req.getPassword())) // F2.5 BCrypt
                .fullName(req.getFullName())
                .role(asVendor ? Role.VENDOR : Role.USER)
                .enabled(false)   // chờ OTP
                .locked(false)
                .build();
        userRepository.save(user);

        // Luồng người bán: tạo cửa hàng gắn với chủ, trạng thái chờ Manager/Admin phê duyệt
        if (asVendor) {
            Store store = Store.builder()
                    .name(req.getStoreName().trim())
                    .description("")
                    .owner(user)
                    .approved(false)
                    .build();
            storeRepository.save(store);
        }

        String code = otpService.createOtp(req.getEmail(), OtpPurpose.REGISTER);
        mailService.sendOtp(req.getEmail(), code);
        return mailService.isDemoMode() ? code : null;
    }

    /** Xác thực OTP -> kích hoạt tài khoản. */
    @Transactional
    public boolean activate(String email, String otp) {
        if (!otpService.verify(email, OtpPurpose.REGISTER, otp)) return false;
        userRepository.findByEmail(email).ifPresent(u -> { u.setEnabled(true); userRepository.save(u); });
        return true;
    }

    /**
     * F2.4: gửi OTP đặt lại mật khẩu nếu email tồn tại (im lặng nếu không, tránh dò tài khoản).
     * @return mã OTP khi đang ở chế độ demo (chưa cấu hình email) để hiển thị trên trang đặt lại; null nếu đã gửi email thật hoặc email không tồn tại.
     */
    @Transactional
    public String requestPasswordReset(String email) {
        return userRepository.findByEmail(email).map(u -> {
            String code = otpService.createOtp(email, OtpPurpose.RESET_PASSWORD);
            mailService.sendOtp(email, code);
            return mailService.isDemoMode() ? code : null;
        }).orElse(null);
    }

    /** F2.4: xác thực OTP + đặt mật khẩu mới (mã hoá BCrypt). */
    @Transactional
    public boolean resetPassword(String email, String otp, String newPassword) {
        if (!otpService.verify(email, OtpPurpose.RESET_PASSWORD, otp)) return false;
        return userRepository.findByEmail(email).map(u -> {
            u.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(u);
            return true;
        }).orElse(false);
    }
}
