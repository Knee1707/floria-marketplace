package com.starshop.ops;

import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Endpoint đọc DB nặng cho M4 (tìm/giảm nút cổ chai DB bằng cache).
 * @Cacheable: khi CACHE_ENABLED=true dùng Redis cache, khi tắt thì NoOpCacheManager cho đi thẳng xuống DB.
 * @owner: role B (app).
 */
@Service
@RequiredArgsConstructor
public class ReportService {

    private final JdbcTemplate jdbc;

    /** Tổng hợp doanh thu theo cửa hàng — truy vấn nhóm trên bảng đơn hàng (nút cổ chai DB khi dữ liệu lớn). */
    @Cacheable(cacheNames = "report")
    public List<Map<String, Object>> storeRevenue() {
        return jdbc.queryForList(
                "SELECT s.id AS store_id, s.name AS store, " +
                "       COUNT(o.id) AS order_count, " +
                "       COALESCE(SUM(o.total), 0) AS revenue " +
                "FROM stores s " +
                "LEFT JOIN orders o ON o.store_id = s.id " +
                "GROUP BY s.id, s.name " +
                "ORDER BY revenue DESC");
    }
}
