package com.example.demo.tenant;

public record TenantDbConfig(
        String host,
        int    port,
        String database,
        String username,
        String password,
        String driverClassName, // "org.mariadb.jdbc.Driver" | "org.postgresql.Driver"
        String jdbcUrl,         // 예: jdbc:mariadb://host:3306/db?useUnicode=true&characterEncoding=utf8
        long   version,         // 변경 감지용 버전 (증분 or epoch millis)
        long   ttlSeconds       // 선택 (Redis TTL에 활용 가능)
) {}