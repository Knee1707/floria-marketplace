package com.starshop.ops;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Các endpoint vận hành phục vụ kiến trúc AWS 3-tier tự co giãn (đề README):
 *  - GET /health   : ALB target group health check (R6). KHÔNG truy vấn DB.
 *  - GET /instance : trả instance ID + AZ (R2).
 *  - GET /cpu?n=   : endpoint tốn CPU để load test đẩy CPU > 70% cho ASG scale-out (R3, R7).
 *  - GET /report   : đọc DB nặng, có cache (M4).
 * @owner: role B (app).
 */
@RestController
@RequiredArgsConstructor
public class OpsController {

    private final InstanceInfo info;
    private final ReportService reportService;

    /** Health check cho ALB — trả 200 thật nhanh, KHÔNG đụng DB (lý do ở ghi chú M6 của đề). */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("OK");
    }

    /** Trả instance ID + AZ để kiểm chứng ALB phân tải cho nhiều máy ở 2 AZ (R2). */
    @GetMapping("/instance")
    public Map<String, String> instance() {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("instanceId", info.getInstanceId());
        m.put("az", info.getAvailabilityZone());
        return m;
    }

    /** Tốn CPU có kiểm soát bằng n (số vòng lặp). Dùng cố định n trong mọi lần đo chính thức. */
    @GetMapping("/cpu")
    public Map<String, Object> cpu(@RequestParam(defaultValue = "3000000") long n) {
        long start = System.nanoTime();
        double sink = 0;
        for (long i = 1; i <= n; i++) {
            sink += Math.sqrt(i) * Math.sin(i);
        }
        long tookMs = (System.nanoTime() - start) / 1_000_000;
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("n", n);
        m.put("tookMs", tookMs);
        m.put("instanceId", info.getInstanceId());
        m.put("az", info.getAvailabilityZone());
        m.put("sink", sink);
        return m;
    }

    /** Đọc DB nặng (tổng hợp doanh thu). Lần 2 trả nhanh khi bật cache (M4). */
    @GetMapping("/report")
    public Map<String, Object> report() {
        long start = System.nanoTime();
        List<Map<String, Object>> rows = reportService.storeRevenue();
        long tookMs = (System.nanoTime() - start) / 1_000_000;
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("tookMs", tookMs);
        m.put("count", rows.size());
        m.put("rows", rows);
        m.put("instanceId", info.getInstanceId());
        return m;
    }
}
