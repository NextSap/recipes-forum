package be.lesdalton.webapp.servlets;

import be.lesdalton.models.User;
import be.lesdalton.webapp.dao.UserDao;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {
    private static final Logger LOG = LoggerFactory.getLogger(LogoutServlet.class);

    @Inject
    private UserDao userDao;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if(session != null && session.getAttribute("currentUser") != null)
        {
            User auth_user = (User) session.getAttribute("currentUser");
            userDao.revokeAuthToken(auth_user);
            session.invalidate();
        }


        resp.sendRedirect(req.getContextPath() + "/recipes");
    }
}