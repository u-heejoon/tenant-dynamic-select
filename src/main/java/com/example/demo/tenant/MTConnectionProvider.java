package com.example.demo.tenant;


import org.hibernate.engine.jdbc.connections.spi.MultiTenantConnectionProvider;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.SQLException;

@Component
public class MTConnectionProvider implements MultiTenantConnectionProvider<String> {

    private final TenantDataSourceManager dsm;

    public MTConnectionProvider(TenantDataSourceManager dsm) {
        this.dsm = dsm;
    }

    @Override
    public Connection getAnyConnection() throws SQLException {
        // 관리/부트스트랩용. 필요시 공용(default)테넌트 운영.
        return dsm.get("default").getConnection();
    }

    @Override
    public void releaseAnyConnection(Connection connection) throws SQLException {
        connection.close();
    }

    @Override
    public Connection getConnection(String tenantIdentifier) throws SQLException {
        return dsm.get(tenantIdentifier).getConnection();
    }

    @Override
    public void releaseConnection(String tenantIdentifier, Connection connection) throws SQLException {
        connection.close();
    }

    @Override public boolean supportsAggressiveRelease() { return false; }
    @Override public boolean isUnwrappableAs(Class<?> aClass) { return false; }
    @Override public <T> T unwrap(Class<T> aClass) { return null; }
}