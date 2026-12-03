package com.lifemate.service.impl;

import com.baomidou.mybatisplus.extension.conditions.update.UpdateChainWrapper;
import com.lifemate.dto.UserDTO;
import com.lifemate.entity.Blog;
import com.lifemate.mapper.BlogLikeMapper;
import com.lifemate.utils.UserHolder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.test.util.ReflectionTestUtils;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BlogServiceImplTest {

    private final BlogServiceImpl service = spy(new BlogServiceImpl());
    private final BlogLikeMapper blogLikeMapper = mock(BlogLikeMapper.class);
    private final StringRedisTemplate redis = mock(StringRedisTemplate.class);
    private final ZSetOperations<String, String> zset = mock(ZSetOperations.class);

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "blogLikeMapper", blogLikeMapper);
        ReflectionTestUtils.setField(service, "stringRedisTemplate", redis);
        when(redis.opsForZSet()).thenReturn(zset);
        UserDTO user = new UserDTO();
        user.setId(2L);
        UserHolder.saveUser(user);
        UpdateChainWrapper<Blog> update = mock(UpdateChainWrapper.class, RETURNS_SELF);
        doReturn(update).when(service).update();
    }

    @AfterEach
    void tearDown() {
        UserHolder.removeUser();
    }

    @Test
    void likeInsertsIgnoreAndAddsToRedis() {
        when(blogLikeMapper.insertIgnore(1L, 2L)).thenReturn(1);

        service.updateLike(1L);

        verify(zset).add(anyString(), anyString(), anyDouble());
    }

    @Test
    void unlikeDeletesRelationAndRemovesFromRedis() {
        when(blogLikeMapper.insertIgnore(1L, 2L)).thenReturn(0);
        when(blogLikeMapper.delete(1L, 2L)).thenReturn(1);

        service.updateLike(1L);

        verify(zset).remove(anyString(), anyString());
    }
}
