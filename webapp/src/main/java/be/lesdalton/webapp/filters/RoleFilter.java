package be.lesdalton.webapp.filters;

import be.lesdalton.models.Admin;
import be.lesdalton.models.Modo;
import be.lesdalton.models.User;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Locale;

public class RoleFilter implements Filter {

    private String requiredRole = "USER";

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        String param = filterConfig.getInitParameter("requiredRole");
        if (param != null && !param.isBlank()) {
            this.requiredRole = param.trim().toUpperCase(Locale.ROOT);
        }
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        HttpSession session = httpRequest.getSession(false);
        Object rawUser = (session != null) ? session.getAttribute("currentUser") : null;

        if (!(rawUser instanceof User currentUser)) {
            httpResponse.sendRedirect(httpResponse.encodeRedirectURL(httpRequest.getContextPath() + "/login"));
            return;
        }

        if (!isAuthorized(currentUser, requiredRole)) {
            httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Accès refusé");
            return;
        }

        chain.doFilter(request, response);
    }

    private boolean isAuthorized(User user, String role) {
        return switch (role) {
            case "ADMIN" -> user instanceof Admin;
            case "MODO"  -> user instanceof Modo || user instanceof Admin;
            case "USER"  -> true;
            default      -> false;
        };
    }
}