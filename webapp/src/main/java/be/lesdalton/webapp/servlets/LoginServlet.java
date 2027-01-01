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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Optional;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private static final Logger LOG = LoggerFactory.getLogger(LoginServlet.class);

    @Inject
    private UserDao userDao;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // session is verified by the filter alreadyLog
        RequestDispatcher dispatcher = getServletContext().getRequestDispatcher("/WEB-INF/views/login.jsp");
        dispatcher.forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        //reading the form
        String email = req.getParameter("email");
        String password = req.getParameter("password");

        email =  (email != null) ? email.trim() : "";


        User loginRequest;
        try {
            loginRequest = new User(email, password);
        } catch (BackendException e) {
            req.setAttribute("loginValue", email);
            req.setAttribute("errorMessage", "Adresse e-mail ou mot de passe invalide.");
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
            return;
        }

        Optional<User> authenticatedUser = userDao.authenticate(loginRequest);

        // delete the dto and use the objet

        if (authenticatedUser.isPresent()) { // TODO : do a function
            HttpSession session = req.getSession(true);
            session.setAttribute("currentUser", authenticatedUser.get());
            LOG.info("auth Token in session {}",authenticatedUser.get().getAuthToken());

            String redirectUrl = (String) session.getAttribute("redirectUrl");
            if (redirectUrl != null) {
                session.removeAttribute("redirectUrl");
            }

            String target = (redirectUrl != null && redirectUrl.startsWith("/"))
                    ? req.getContextPath() + redirectUrl
                    : req.getContextPath() + "/recipes";

            resp.sendRedirect(resp.encodeRedirectURL(target));
            return;
        }

        req.setAttribute("loginValue", email);
        req.setAttribute("errorMessage", "Identifiant ou mot de passe incorrect.");
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }
}
