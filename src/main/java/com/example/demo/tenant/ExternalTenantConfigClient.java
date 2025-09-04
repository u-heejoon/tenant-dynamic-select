package com.example.demo.tenant;

public interface ExternalTenantConfigClient {
    TenantDbConfig fetch(String tenantId);
}