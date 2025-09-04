package com.example.demo.tenant;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ExternalTenantConfigClientImpl implements ExternalTenantConfigClient {

    private final RestClient rest;

    public ExternalTenantConfigClientImpl(@Value("${tenant-config.base-url}") String baseUrl) {
        this.rest = RestClient.builder().baseUrl(baseUrl).build();
    }

    @Override
    @CircuitBreaker(name = "tenantConfigApi", fallbackMethod = "defaultConfig")
    public TenantDbConfig fetch(String tenantId) {
        // 외부 API 규격에 맞게 수정
        return rest.get()
                .uri("/tenants/{tenantId}/db-config", tenantId)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(TenantDbConfig.class);
    }


    public TenantDbConfig defaultConfig(Throwable e) {
        return new TenantDbConfig(
                "mariadb-tenant-a",
                3306,
                "tenant_a",
                "appuser",
                "apppass",
                "org.mariadb.jdbc.Driver",
                "jdbc:mariadb://mariadb-tenant-a:3306/tenant_a?useUnicode=true&characterEncoding=utf8&connectionTimeZone=UTC",
                1L,
                1800L
        );
    }
}