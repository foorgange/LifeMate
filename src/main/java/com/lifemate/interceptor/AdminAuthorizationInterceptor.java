package com.lifemate.interceptor;

import com.lifemate.utils.UserHolder;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/** 管理写接口鉴权：店铺、优惠券和上传的写操作仅允许配置的管理员调用。 */
public class AdminAuthorizationInterceptor implements HandlerInterceptor {

    private final Set<Long> adminUserIds;

    public AdminAuthorizationInterceptor(String adminUserIds) {
        this.adminUserIds = Arrays.stream(adminUserIds.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .map(Long::valueOf)
                .collect(Collectors.toSet());
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String method = request.getMethod();
        if ("GET".equalsIgnoreCase(method) || "HEAD".equalsIgnoreCase(method)
                || "OPTIONS".equalsIgnoreCase(method)) {
            return true;
        }
        if (!isManagedWritePath(request.getRequestURI())) {
            return true;
        }
        if (UserHolder.getUser() == null || !adminUserIds.contains(UserHolder.getUser().getId())) {
            response.setStatus(403);
            return false;
        }
        return true;
    }

    private boolean isManagedWritePath(String path) {
        return path.equals("/shop") || path.startsWith("/shop/")
                || path.equals("/voucher") || path.startsWith("/voucher/")
                || path.equals("/upload") || path.startsWith("/upload/");
    }
}
