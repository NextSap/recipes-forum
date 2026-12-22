package be.lesdalton.webapp.filters;

import be.lesdalton.models.User;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

public class NavContextFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpSession  session = req.getSession(false);
        Object objUser= (session != null) ? session.getAttribute("currentUser") : null ;

        boolean isAdmin = false;
        boolean isModo = false;

        if(objUser instanceof User user ){
            isAdmin = user.isAuthorized("ADMIN");
            isModo = user.isAuthorized("MODO");
        }
        req.setAttribute("isAuthenticated", objUser != null);
        req.setAttribute("canModerate", isModo);
        req.setAttribute("isAdmin", isAdmin);

        chain.doFilter(request, response);
    }
}
