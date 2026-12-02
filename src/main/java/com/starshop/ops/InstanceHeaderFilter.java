package com.starshop.ops;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Gắn header X-Instance-Id và X-AZ vào MỌI response để ALB/k6 đếm được request rơi vào instance/AZ nào (R2).
 * Đồng thời đặt request attribute để JSP hiển thị (trang chủ cho thấy instance + AZ).
 * @owner: role B (app).
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@RequiredArgsConstructor
public class InstanceHeaderFilter extends OncePerRequestFilter {

    private final InstanceInfo instanceInfo;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        response.setHeader("X-Instance-Id", instanceInfo.getInstanceId());
        response.setHeader("X-AZ", instanceInfo.getAvailabilityZone());
        request.setAttribute("instanceId", instanceInfo.getInstanceId());
        request.setAttribute("az", instanceInfo.getAvailabilityZone());
        chain.doFilter(request, response);
    }
}
