package com.example.demo.tenant;


import com.github.benmanes.caffeine.cache.*;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class TenantConfigCache {

    private final RedisTemplate<String, TenantDbConfig> redis;
    private final ExternalTenantConfigClient external;

    private final LoadingCache<String, TenantDbConfig> local;

    public TenantConfigCache(RedisTemplate<String, TenantDbConfig> redis,
                             ExternalTenantConfigClient external) {
        this.redis = redis;
        this.external = external;

        this.local = Caffeine.newBuilder()
                .maximumSize(10_000)                          // 테넌트 메타 캐시 상한
                .expireAfterWrite(Duration.ofMinutes(5))
                .refreshAfterWrite(Duration.ofMinutes(1))
                .build(this::loadFromRedisOrApi);
    }

    public TenantDbConfig get(String tenantId) {
        return local.get(tenantId);
    }

    public void invalidate(String tenantId) {
        local.invalidate(tenantId);
    }

    private TenantDbConfig loadFromRedisOrApi(String tenantId) {
        String key = "tenant:db:" + tenantId;
        TenantDbConfig cfg = redis.opsForValue().get(key);
        if (cfg != null) return cfg;

        TenantDbConfig fresh = external.fetch(tenantId);
        if (fresh == null) throw new IllegalStateException("No DB config for tenant " + tenantId);

        Duration ttl = fresh.ttlSeconds() > 0 ? Duration.ofSeconds(fresh.ttlSeconds()) : Duration.ofMinutes(30);
        redis.opsForValue().set(key, fresh, ttl);
        return fresh;
    }
}