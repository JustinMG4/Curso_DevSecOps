package com.securebank.security.replay;

import java.time.Duration;
import java.util.Optional;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class RedisTemporarySecurityStore implements TemporarySecurityStore {
    private final StringRedisTemplate redis;
    public RedisTemporarySecurityStore(StringRedisTemplate redis) { this.redis = redis; }
    public void put(String key, String value, Duration ttl) { redis.opsForValue().set(key, value, ttl); }
    public Optional<String> getAndDelete(String key) { return Optional.ofNullable(redis.opsForValue().getAndDelete(key)); }
    public boolean setIfAbsent(String key, String value, Duration ttl) { return Boolean.TRUE.equals(redis.opsForValue().setIfAbsent(key, value, ttl)); }
}
