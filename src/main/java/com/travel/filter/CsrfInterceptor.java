package com.travel.filter;

import com.travel.util.CsrfUtil;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class CsrfInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        request.setAttribute("csrfToken", CsrfUtil.ensure(request.getSession()));
        if ("POST".equalsIgnoreCase(request.getMethod()) &&
                !CsrfUtil.valid(request.getSession(), request.getParameter("_csrf"))) {
            response.sendError(403, "请求校验失败，请刷新页面后重试");
            return false;
        }
        return true;
    }
}
