package com.lifemate.interceptor;

import com.lifemate.dto.UserDTO;
import com.lifemate.utils.UserHolder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdminAuthorizationInterceptorTest {

    private final AdminAuthorizationInterceptor interceptor =
            new AdminAuthorizationInterceptor("1, 3");

    @AfterEach
    void tearDown() {
        UserHolder.removeUser();
    }

    @Test
    void nonAdminCannotWriteShop() {
        UserHolder.saveUser(user(2L));
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertFalse(interceptor.preHandle(
                request("POST", "/shop"), response, new Object()));
        assertEquals(403, response.getStatus());
    }

    @Test
    void adminCanWriteShop() {
        UserHolder.saveUser(user(1L));

        assertTrue(interceptor.preHandle(
                request("PUT", "/shop"), new MockHttpServletResponse(), new Object()));
    }

    @Test
    void publicGetIsNotBlocked() {
        UserHolder.saveUser(user(2L));

        assertTrue(interceptor.preHandle(
                request("GET", "/shop/1"), new MockHttpServletResponse(), new Object()));
    }

    @Test
    void seckillOrderPathIsNotTreatedAsVoucherAdminPath() {
        UserHolder.saveUser(user(2L));

        assertTrue(interceptor.preHandle(
                request("POST", "/voucher-order/seckill/1"),
                new MockHttpServletResponse(), new Object()));
    }

    private MockHttpServletRequest request(String method, String uri) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setMethod(method);
        request.setRequestURI(uri);
        return request;
    }

    private UserDTO user(Long id) {
        UserDTO user = new UserDTO();
        user.setId(id);
        return user;
    }
}
