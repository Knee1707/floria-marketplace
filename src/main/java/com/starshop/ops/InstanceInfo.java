package com.starshop.ops;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Đọc EC2 instance metadata qua IMDSv2 (R2 của đề AWS 3-tier).
 * Khi KHÔNG chạy trên EC2 (máy cá nhân), tự fallback về hostname để app vẫn chạy bình thường.
 * @owner: role B (app) — phục vụ ALB phân tải & load test k6.
 */
@Slf4j
@Getter
@Component
public class InstanceInfo {

    private static final String IMDS = "http://169.254.169.254/latest";

    private String instanceId = "local";
    private String availabilityZone = "local";

    @PostConstruct
    void init() {
        try {
            HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofMillis(800)).build();

            // IMDSv2: lấy token trước (PUT), TTL 6 giờ
            HttpRequest tokenReq = HttpRequest.newBuilder(URI.create(IMDS + "/api/token"))
                    .timeout(Duration.ofSeconds(1))
                    .header("X-aws-ec2-metadata-token-ttl-seconds", "21600")
                    .PUT(HttpRequest.BodyPublishers.noBody())
                    .build();
            String token = client.send(tokenReq, HttpResponse.BodyHandlers.ofString()).body();

            this.instanceId = get(client, token, "/meta-data/instance-id");
            this.availabilityZone = get(client, token, "/meta-data/placement/availability-zone");
            log.info("[InstanceInfo] EC2 instanceId={}, az={}", instanceId, availabilityZone);
        } catch (Exception ex) {
            // Không phải EC2 (hoặc không có IMDS) -> dùng hostname cho dễ phân biệt khi test local
            try {
                this.instanceId = InetAddress.getLocalHost().getHostName();
            } catch (Exception ignore) {
                this.instanceId = "local";
            }
            this.availabilityZone = "local";
            log.info("[InstanceInfo] Không đọc được IMDS (chạy ngoài EC2). Dùng hostname={}", instanceId);
        }
    }

    private String get(HttpClient client, String token, String path) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(IMDS + path))
                .timeout(Duration.ofSeconds(1))
                .header("X-aws-ec2-metadata-token", token)
                .GET()
                .build();
        return client.send(req, HttpResponse.BodyHandlers.ofString()).body();
    }
}
