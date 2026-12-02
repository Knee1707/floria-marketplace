package com.starshop.service.customer;

import java.math.BigDecimal;
import java.util.Map;

/** Thanh toán VNPAY sandbox (F3.11 — chức năng sáng tạo). @owner: L. */
public interface VnpayService {
    /** Đã cấu hình TMN code + hash secret sandbox thật hay chưa. */
    boolean isConfigured();
    /** Tạo URL chuyển hướng sang cổng VNPAY. */
    String createPaymentUrl(BigDecimal amountVnd, String txnRef, String orderInfo, String clientIp);
    /** Tạo query callback đã ký (dùng cho cổng VNPAY GIẢ LẬP khi chưa cấu hình sandbox thật). */
    String buildMockReturnQuery(String txnRef, BigDecimal amountVnd, String responseCode);
    /** Xác thực chữ ký của tham số trả về từ VNPAY. */
    boolean verifyReturn(Map<String, String> params);
}
