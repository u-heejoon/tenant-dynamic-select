package com.example.demo.tenant;


import com.github.benmanes.caffeine.cache.*;
import com.zaxxer.hikari.*;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TenantDataSourceManager {

    private final TenantConfigCache cfgCache;
    private final ConcurrentHashMap<String, Long> currentVersion = new ConcurrentHashMap<>();

    // 동시에 유지할 풀 상한 (활성 테넌트 수 기준으로 조정)
    private static final int ACTIVE_POOL_LIMIT = 120;

    private final LoadingCache<String, HikariDataSource> dsCache = Caffeine.newBuilder()
            .maximumSize(ACTIVE_POOL_LIMIT)
            .expireAfterAccess(Duration.ofMinutes(15)) // 미사용시 제거 → close()
            .removalListener((String tenant, HikariDataSource ds, RemovalCause cause) -> {
                if (ds != null) ds.close();
            })
            .build(this::createOrReloadDataSource);

    public TenantDataSourceManager(TenantConfigCache cfgCache) {
        this.cfgCache = cfgCache;
    }

    public DataSource get(String tenantId) {
        return dsCache.get(tenantId);
    }

    /** 외부에서 버전 증가 이벤트 수신 시 호출(Pub/Sub 등) */
    public void refreshIfConfigChanged(String tenantId, long newVersion) {
        long cur = currentVersion.getOrDefault(tenantId, -1L);
        if (newVersion > cur) {
            dsCache.invalidate(tenantId); // 다음 접근 시 새 풀 생성
        }
    }

    private HikariDataSource createOrReloadDataSource(String tenantId) {
        TenantDbConfig cfg = cfgCache.get(tenantId);
        currentVersion.put(tenantId, cfg.version());

        HikariConfig hc = new HikariConfig();
        hc.setJdbcUrl(cfg.jdbcUrl());
        hc.setUsername(cfg.username());
        hc.setPassword(cfg.password());
        hc.setDriverClassName(cfg.driverClassName());

        // 풀 크기: 다테넌트 환경에 맞게 작게
        hc.setMaximumPoolSize(3);    // 핫 테넌트만 5~10으로 올리는 전략 권장
        hc.setMinimumIdle(0);        // 미리 커넥션 생성하지 않음 (지연생성 핵심)
        hc.setConnectionTimeout(10_000);
        hc.setValidationTimeout(3_000);
        hc.setIdleTimeout(60_000);
        hc.setKeepaliveTime(30_000);
        hc.setMaxLifetime(600_000);  // DB 서버 세션 타임아웃보다 1~2분 짧게
        hc.setPoolName("tenant-" + tenantId);

        // hc.setConnectionTestQuery("SELECT 1"); // 필요 시

        return new HikariDataSource(hc);
    }
}