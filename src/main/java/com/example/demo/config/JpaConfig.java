package com.example.demo.config;


import com.example.demo.tenant.CurrentTenantResolver;
import com.example.demo.tenant.MTConnectionProvider;
import org.hibernate.cfg.AvailableSettings;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.*;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;

import javax.sql.DataSource;
import java.io.PrintWriter;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

@Configuration
@EnableJpaRepositories(basePackages = "com.example.demo.domain")
public class JpaConfig {

    // EntityManagerFactoryBuilder가 DataSource를 요구할 수 있어 dummy DS 제공
    @Bean
    public DataSource dummyDataSource() {
        return new DataSource() {
            @Override public Connection getConnection() { throw new UnsupportedOperationException(); }
            @Override public Connection getConnection(String username, String password) { throw new UnsupportedOperationException(); }
            @Override public <T> T unwrap(Class<T> iface) { throw new UnsupportedOperationException(); }
            @Override public boolean isWrapperFor(Class<?> iface) { return false; }
            @Override public PrintWriter getLogWriter() { return null; }
            @Override public void setLogWriter(PrintWriter out) {}
            @Override public void setLoginTimeout(int seconds) {}
            @Override public int getLoginTimeout() { return 0; }
            @Override public Logger getParentLogger() { return Logger.getGlobal(); }
        };
    }

    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(
            EntityManagerFactoryBuilder builder,
            DataSource dummyDataSource,
            MTConnectionProvider mtProvider,
            CurrentTenantResolver tenantResolver,
            @Value("${spring.jpa.properties.hibernate.dialect:org.hibernate.dialect.MySQLDialect}") String dialect
    ) {
        Map<String, Object> props = new HashMap<>();
        props.put(AvailableSettings.MULTI_TENANT_CONNECTION_PROVIDER, mtProvider);
        props.put(AvailableSettings.MULTI_TENANT_IDENTIFIER_RESOLVER, tenantResolver);
        props.put(AvailableSettings.DIALECT, dialect);

        return builder
                .dataSource(dummyDataSource)
                .packages("com.example.demo.domain")
                .properties(props)
                .build();
    }
}