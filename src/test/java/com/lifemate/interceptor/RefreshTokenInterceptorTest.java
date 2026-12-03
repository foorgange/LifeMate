package com.lifemate.interceptor;

import com.lifemate.dto.UserDTO;
import com.lifemate.utils.UserHolder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class RefreshTokenInterceptorTest {

    private final RefreshTokenInterceptor interceptor =
            new RefreshTokenInterceptor(mock(StringRedisTemplate.class));

    @AfterEach
    void tearDown() {
        UserHolder.removeUser();
    }

    @Test
    void preHandleClearsPreviousUserWhenTokenMissing() {
        UserHolder.saveUser(user());

        boolean result = interceptor.preHandle(
                new MockHttpServletRequest(), new MockHttpServletResponse(), new Object());

        assertTrue(result);
        assertNull(UserHolder.getUser(), "无 token 请求不能继承上一个请求的用户");
    }

    @Test
    void afterCompletionAlwaysClearsUser() {
        UserHolder.saveUser(user());

        interceptor.afterCompletion(
                new MockHttpServletRequest(), new MockHttpServletResponse(), new Object(), null);

        assertNull(UserHolder.getUser());
    }

    private UserDTO user() {
        UserDTO user = new UserDTO();
        user.setId(1L);
        return user;
    }
}
