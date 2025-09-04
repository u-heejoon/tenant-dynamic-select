package com.example.demo.config;

import com.example.demo.tenant.TenantDbConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.*;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.*;

@Configuration
public class RedisConfig {

    @Bean
    public RedisConnectionFactory redisConnectionFactory(
            @Value("${spring.data.redis.host}") String host,
            @Value("${spring.data.redis.port}") int port
            // , @Value("${spring.data.redis.password:}") String password
    ) {
        RedisStandaloneConfiguration cfg = new RedisStandaloneConfiguration(host, port);
        // if (!password.isBlank()) cfg.setPassword(RedisPassword.of(password));
        return new LettuceConnectionFactory(cfg);
    }

    @Bean
    public RedisTemplate<String, TenantDbConfig> tenantConfigRedisTemplate(RedisConnectionFactory cf) {
        var template = new RedisTemplate<String, TenantDbConfig>();
        template.setConnectionFactory(cf);
        template.setKeySerializer(new StringRedisSerializer());

        var valueSer = new Jackson2JsonRedisSerializer<>(TenantDbConfig.class);
        template.setValueSerializer(valueSer);

        template.afterPropertiesSet();
        return template;
    }
}
