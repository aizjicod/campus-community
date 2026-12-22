package com.campuscommunity.filter;

import com.campuscommunity.util.SessionUtil;
import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** Authentication: sends visitors to the login page. Protected URLs are listed in web.xml. */
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        if (SessionUtil.getCurrentUser(request) == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }
        chain.doFilter(request, response);
    }
}
