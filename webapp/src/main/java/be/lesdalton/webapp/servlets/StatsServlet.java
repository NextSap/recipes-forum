package be.lesdalton.webapp.servlets;

import be.lesdalton.dto.StatsDto;
import be.lesdalton.exception.BackendException;
import be.lesdalton.webapp.dao.StatsDao;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/modo/stats")
public class StatsServlet extends HttpServlet {

    @Inject
    private StatsDao statsDao;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            HttpSession session = req.getSession(false);
            if (session != null) {
                Object statsMessage = session.getAttribute("statsMessage");
                if (statsMessage != null) {
                    req.setAttribute("message", statsMessage);
                    session.removeAttribute("statsMessage");
                }

                String apiKey = (String) session.getAttribute("apiKey");
                StatsDto stats = statsDao.getStats(apiKey);
                req.setAttribute("stats", stats);
            }
        } catch (BackendException e) {
            req.setAttribute("error", e.getMessage());
        }
        req.getRequestDispatcher("/WEB-INF/views/stats.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            HttpSession session = req.getSession(false);
            if (session != null) {
                String apiKey = (String) session.getAttribute("apiKey");
                statsDao.recompute(apiKey);
                session.setAttribute("statsMessage", "Statistiques recalculées.");
            }
        } catch (BackendException e) {
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/stats.jsp").forward(req, resp);
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/modo/stats");
    }
}
