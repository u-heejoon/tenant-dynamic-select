package com.example.demo.web;

import com.example.demo.tenant.TenantContext;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
public class TenantFilter implements Filter {
    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        try {
            HttpServletRequest http = (HttpServletRequest) req;
            // 예: 헤더로 테넌트 식별. 필요 시 서브도메인 파싱 로직으로 교체
            String tenantId = http.getHeader("X-Tenant-Id");
            if (tenantId == null || tenantId.isBlank()) {
                throw new IllegalArgumentException("X-Tenant-Id header is required");
            }
            TenantContext.set(tenantId);
            chain.doFilter(req, res);
        } finally {
            TenantContext.clear();
        }
    }
}