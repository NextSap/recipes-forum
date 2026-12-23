package be.lesdalton.webapp.filters;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

public class AlreadyLogFilter implements Filter {
//    @Override
//    public void Init(FilterConfig filterConfig) throws ServletException
//    {
//    }
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException
    {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        HttpSession session = httpRequest.getSession(false);
        Object user = (session != null) ? session.getAttribute("currentUser") : null;

        if (user != null) {
            httpResponse.sendRedirect(
                    httpResponse.encodeRedirectURL(httpRequest.getContextPath() + "/") // add the welcom page
            );
            return;
        }

        chain.doFilter(request, response);
    }
//    @Override
//    public void Destroy()
//    {
//
//    }
}
