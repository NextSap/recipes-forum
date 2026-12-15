package be.lesdalton.webapp.filters;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

public class AuthFilter implements Filter {
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        Filter.super.init(filterConfig);
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        HttpSession session = httpRequest.getSession(false); // false so we don't create a session if no user log
        Object user = (session != null) ? session.getAttribute("currentUser") : null;

        if (user == null) {
            String contextPath = httpRequest.getContextPath();
            String uri = httpRequest.getRequestURI();
            String queryString = httpRequest.getQueryString();
            String targetUrl = uri.substring(contextPath.length())
                    + (queryString != null ? "?" + queryString : "");

            HttpSession newSession = httpRequest.getSession(true);
            newSession.setAttribute("redirectUrl", targetUrl);

            httpResponse.sendRedirect(httpResponse.encodeRedirectURL(contextPath + "/login"));
            return;
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        Filter.super.destroy();
    }
}
