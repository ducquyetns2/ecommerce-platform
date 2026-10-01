package com.ducquyet.ecommerce_platform.common.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.redisson.spring.cache.RedissonSpringCacheManager;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.redisson.spring.cache.CacheConfig;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@EnableCaching
@Configuration
public class RedissonCacheConfig {
    @Bean
    CacheManager cacheManager(RedissonClient redissonClient) {
        Map<String, CacheConfig> config = new HashMap<>();
        config.put("auth", new CacheConfig(
                Duration.ofMinutes(10).toMillis(),
                Duration.ofMinutes(5).toMillis()
        ));
        config.put("users", new CacheConfig(
                Duration.ofMinutes(10).toMillis(),
                Duration.ofMinutes(5).toMillis()
        ));
        config.put("orders", new CacheConfig(
                Duration.ofMinutes(15).toMillis(),
                Duration.ofMinutes(10).toMillis()
        ));
        config.put("products", new CacheConfig(
                Duration.ofMinutes(30).toMillis(),
                Duration.ofMinutes(10).toMillis()
        ));
        return new RedissonSpringCacheManager(redissonClient, config);
    }
}
