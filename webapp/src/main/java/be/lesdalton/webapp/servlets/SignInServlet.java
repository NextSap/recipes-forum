package be.lesdalton.webapp.servlets;

import be.lesdalton.exception.BackendException;
import be.lesdalton.models.User;
import be.lesdalton.webapp.dao.UserDao;
import jakarta.inject.Inject;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Optional;

@WebServlet("/sign-in")
public class SignInServlet extends HttpServlet {

    private static final Logger LOG = LoggerFactory.getLogger(SignInServlet.class);
    @Inject
    private UserDao userDao;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        RequestDispatcher dispatcher = getServletContext().getRequestDispatcher("/WEB-INF/views/sign-in.jsp");
        dispatcher.forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String firstname = req.getParameter("firstname");
        String lastname = req.getParameter("lastname");

        email =  (email != null) ? email.trim() : "";
        firstname = (firstname != null) ? firstname.trim() : "";
        lastname = (lastname != null) ? lastname.trim() : "";


        User signInRequest;

        try {
            signInRequest = new User(email, firstname, lastname, password);
        }catch (BackendException e)
        {
            req.setAttribute("loginValue", email);
            req.setAttribute("firstname", firstname);
            req.setAttribute("lastname", lastname);
            req.setAttribute("errorMessage", "Tout les champs doivent être rempli et l'adresse email doit être correct.");
            req.getRequestDispatcher("/WEB-INF/views/sign-in.jsp").forward(req, resp);
            return;
        }

        Optional<User> createdUser = userDao.createAccount(signInRequest);

        if (createdUser.isPresent()) {
            User sessionUser = createdUser.get();

            LOG.info("user for session{}", sessionUser.getAuthToken());
            HttpSession session = req.getSession(true);
            session.setAttribute("currentUser", sessionUser);

            String redirectUrl = (String) session.getAttribute("redirectUrl");
            if (redirectUrl != null) {
                session.removeAttribute("redirectUrl");
            }

            String target = (redirectUrl != null && redirectUrl.startsWith("/"))
                    ? req.getContextPath() + redirectUrl
                    : req.getContextPath() + "/recipes";

            resp.sendRedirect(target);
            return;
        }

        req.setAttribute("loginValue", email);
        req.setAttribute("firstname", firstname);
        req.setAttribute("lastname", lastname);
        req.setAttribute("errorMessage", "Impossible de créer le compte (email déjà utilisé ou service indisponible).");
        req.getRequestDispatcher("/WEB-INF/views/sign-in.jsp").forward(req, resp);
    }
}
