package be.lesdalton.webapp.servlets;

import be.lesdalton.models.User;
import be.lesdalton.webapp.dao.UserDao;
import be.lesdalton.dto.UserLoginDto;
import be.lesdalton.exception.BackendException;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.inject.Inject;

import java.io.IOException;
import java.util.Optional;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Inject
    private UserDao userDao;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if(session != null && session.getAttribute("currentUser") != null)
        {
            resp.sendRedirect(req.getContextPath() + "/recipes");
            return;
        }
        RequestDispatcher dispatcher = getServletContext().getRequestDispatcher("/WEB-INF/views/login.jsp");
        dispatcher.forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        //reading the form
        String email = req.getParameter("email");
        String password = req.getParameter("password");

        if ((email == null || email.isBlank()) || (password == null || password.isBlank())) {
            req.setAttribute("errorMessage", "Veuillez renseigner votre identifiant et votre mot de passe.");
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
            return;
        }

        UserLoginDto loginRequest = new UserLoginDto(email.trim(), password);
        Optional<User> authenticatedUser = userDao.authenticate(loginRequest);

        if (authenticatedUser.isPresent()) {
            HttpSession session = req.getSession(true);
            session.setAttribute("currentUser", authenticatedUser.get());

            String redirectUrl = (String) session.getAttribute("redirectUrl");
            if (redirectUrl != null) {
                session.removeAttribute("redirectUrl");
            }

            String target = (redirectUrl != null && redirectUrl.startsWith("/"))
                    ? req.getContextPath() + redirectUrl
                    : req.getContextPath() + "/";

            resp.sendRedirect(resp.encodeRedirectURL(target));
            return;
        }

        req.setAttribute("loginValue", email.trim());
        req.setAttribute("errorMessage", "Identifiant ou mot de passe incorrect.");
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }
}
