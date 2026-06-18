package com.travel.filter;

import com.travel.entity.User;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        User user = (User) request.getSession().getAttribute("loginUser");
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login?required=1");
            return false;
        }
        if (request.getRequestURI().contains("/admin/") && !"admin".equals(user.getRole())) {
            response.sendError(403);
            return false;
        }
        return true;
    }
}
