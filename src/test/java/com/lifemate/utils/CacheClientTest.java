package com.lifemate.utils;

import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CacheClientTest {

    @Test
    void logicalExpireCacheMissLoadsFromDatabase() {
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        ValueOperations<String, String> values = mock(ValueOperations.class);
        when(redis.opsForValue()).thenReturn(values);
        when(values.get("cache:shop:1")).thenReturn(null);
        CacheClient client = new CacheClient(redis);
        Object expected = new Object();

        Object result = client.queryWithLogicalExpire(
                "cache:shop:", 1L, Object.class, id -> expected, 30L, TimeUnit.MINUTES);

        assertSame(expected, result);
        verify(values).set(eq("cache:shop:1"), anyString());
    }
}
