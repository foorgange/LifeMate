package com.lifemate.service.impl;

import com.lifemate.dto.UserDTO;
import com.lifemate.utils.RedisConstants;
import com.lifemate.utils.UserHolder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceImplTest {

    private final StringRedisTemplate redis = mock(StringRedisTemplate.class);
    private final UserServiceImpl service = new UserServiceImpl();

    UserServiceImplTest() {
        ReflectionTestUtils.setField(service, "stringRedisTemplate", redis);
    }

    @AfterEach
    void tearDown() {
        UserHolder.removeUser();
    }

    @Test
    void consumeCodeUsesAtomicScript() {
        when(redis.execute(any(RedisScript.class), anyList(), any(Object[].class)))
                .thenReturn("123456");

        assertEquals("123456", service.consumeCode("13800000000"));
    }

    @Test
    void logoutDeletesTokenAndClearsThreadLocal() {
        UserDTO user = new UserDTO();
        user.setId(1L);
        UserHolder.saveUser(user);

        assertTrue(service.logout("token-1").getSuccess());

        verify(redis).delete(RedisConstants.LOGIN_USER_KEY + "token-1");
        assertNull(UserHolder.getUser());
    }
}
