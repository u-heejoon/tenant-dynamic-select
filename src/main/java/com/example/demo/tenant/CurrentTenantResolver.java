package com.example.demo.tenant;

import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.stereotype.Component;

@Component
public class CurrentTenantResolver implements CurrentTenantIdentifierResolver<String> {
    private static final String BOOTSTRAP_TENANT = "default"; // 부팅/관리용 안전값

    @Override
    public String resolveCurrentTenantIdentifier() {
        String t = TenantContext.get();
        return (t != null && !t.isBlank()) ? t : BOOTSTRAP_TENANT;
    }
    @Override
    public boolean validateExistingCurrentSessions() { return true; }
}