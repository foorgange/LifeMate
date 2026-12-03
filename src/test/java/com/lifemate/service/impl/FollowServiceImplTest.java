package com.lifemate.service.impl;

import com.lifemate.dto.UserDTO;
import com.lifemate.mapper.FollowMapper;
import com.lifemate.utils.UserHolder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.SetOperations;
import org.springframework.test.util.ReflectionTestUtils;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class FollowServiceImplTest {

    private final FollowServiceImpl service = new FollowServiceImpl();
    private final FollowMapper followMapper = mock(FollowMapper.class);
    private final StringRedisTemplate redis = mock(StringRedisTemplate.class);
    private final SetOperations<String, String> set = mock(SetOperations.class);

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "followMapper", followMapper);
        ReflectionTestUtils.setField(service, "stringRedisTemplate", redis);
        when(redis.opsForSet()).thenReturn(set);
        UserDTO user = new UserDTO();
        user.setId(1L);
        UserHolder.saveUser(user);
    }

    @AfterEach
    void tearDown() {
        UserHolder.removeUser();
    }

    @Test
    void followAddsToRedisAfterInsert() {
        when(followMapper.insertIgnore(1L, 2L)).thenReturn(1);

        service.follow(2L, true);

        verify(set).add(anyString(), anyString());
    }

    @Test
    void duplicateFollowDoesNotTouchRedis() {
        when(followMapper.insertIgnore(1L, 2L)).thenReturn(0);

        service.follow(2L, true);

        verifyNoInteractions(set);
    }

    @Test
    void unfollowRemovesFromRedis() {
        when(followMapper.deleteByUserAndFollow(1L, 2L)).thenReturn(1);

        service.follow(2L, false);

        verify(set).remove(anyString(), anyString());
    }
}
