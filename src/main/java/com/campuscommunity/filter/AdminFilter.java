package com.campuscommunity.filter;

import com.campuscommunity.model.User;
import com.campuscommunity.util.SessionUtil;
import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** Authorization: only administrators may open /admin/*. Runs after AuthFilter. */
public class AdminFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        User user = SessionUtil.getCurrentUser((HttpServletRequest) req);

        if (user == null || !User.ROLE_ADMIN.equals(user.getRole())) {
            ((HttpServletResponse) res).sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        chain.doFilter(req, res);
    }
}
