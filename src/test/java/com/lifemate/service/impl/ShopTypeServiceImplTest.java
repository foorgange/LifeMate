package com.lifemate.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.conditions.query.QueryChainWrapper;
import com.lifemate.dto.Result;
import com.lifemate.entity.ShopType;
import com.lifemate.utils.RedisConstants;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ShopTypeServiceImplTest {

    @Test
    void cacheMissWritesSingleJsonWithTtl() {
        ShopTypeServiceImpl service = spy(new ShopTypeServiceImpl());
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        ValueOperations<String, String> values = mock(ValueOperations.class);
        ReflectionTestUtils.setField(service, "stringRedisTemplate", redis);
        when(redis.opsForValue()).thenReturn(values);
        when(values.get(RedisConstants.SHOP_TYPE_KEY)).thenReturn(null);
        QueryChainWrapper<ShopType> query = mock(QueryChainWrapper.class, RETURNS_SELF);
        doReturn(query).when(service).query();
        when(query.list()).thenReturn(Collections.singletonList(new ShopType()));

        Result result = service.querySort();

        assertTrue(result.getSuccess());
        verify(values).set(eq(RedisConstants.SHOP_TYPE_KEY), anyString(), eq(30L), eq(TimeUnit.MINUTES));
    }
}
