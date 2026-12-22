package be.lesdalton.webapp.servlets;

import be.lesdalton.enums.ScopeEnum;
import be.lesdalton.models.Recipe;
import be.lesdalton.models.RecipePage;
import be.lesdalton.models.RecipeSearchCriteria;
import be.lesdalton.webapp.dao.RecipeDao;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@WebServlet("/recipes/moderation")
public class ModerationRecipesServlet extends HttpServlet {

    private static final List<String> ALLOWED_STATUSES = List.of("TO_VALIDATE", "REJECTED", "ARCHIVED");
    private static final String FLASH_SUCCESS = "flashSuccess";
    private static final String FLASH_ERROR = "flashError";

    @Inject
    private RecipeDao recipeDao;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("basePath", req.getContextPath() + "/recipes/moderation");
        req.setAttribute("showStatusBadge", true);
        req.setAttribute("selectedStatus", "TO_VALIDATE");

        HttpSession session = req.getSession(false);
        String apiKey = (session != null) ? (String) session.getAttribute("apiKey") : null;
        popFlashMessages(session, req);

        try {
            String rawStatus = req.getParameter("status");
            String status = (rawStatus == null || rawStatus.isBlank())
                    ? "TO_VALIDATE"
                    : rawStatus.trim().toUpperCase(Locale.ROOT);

            if (!ALLOWED_STATUSES.contains(status)) {
                throw new IllegalArgumentException("Statut non autorisé dans l'espace de modération.");
            }

            req.setAttribute("selectedStatus", status);
            req.setAttribute("emptyMessage", switch (status) {
                case "REJECTED" -> "Aucune recette refusée.";
                case "ARCHIVED" -> "Aucune recette archivée.";
                default -> "Aucune recette en attente de validation.";
            });

            RecipeSearchCriteria criteria = RecipeSearchCriteria.newBuilder()
                    .status(status)
                    .sortBy("CREATION_DATE")
                    .sortDir("TO_VALIDATE".equals(status) ? "ASC" : "DESC")
                    .page(parsePage(req.getParameter("page")))
                    .build();

            RecipePage recipePage = Recipe.findRecipes(recipeDao, criteria, ScopeEnum.STAFF, apiKey);
            req.setAttribute("recipePage", recipePage);
        } catch (IllegalArgumentException e) {
            appendError(req, e.getMessage());
        } catch (Exception e) {
            appendError(req, "Impossible de charger les recettes : " + e.getMessage());
        }

        req.getRequestDispatcher("/WEB-INF/views/moderation-recipes.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        String redirectUrl = req.getContextPath() + req.getServletPath() + "?status=TO_VALIDATE";
        String[] selectedIdsParam = req.getParameterValues("selectedIds");
        String rawAction = req.getParameter("action");

        if (selectedIdsParam == null || selectedIdsParam.length == 0) {
            setFlash(req, FLASH_ERROR, "Veuillez sélectionner au moins une recette.");
            resp.sendRedirect(redirectUrl);
            return;
        }

        if (rawAction == null || rawAction.isBlank()) {
            setFlash(req, FLASH_ERROR, "Action de modération manquante.");
            resp.sendRedirect(redirectUrl);
            return;
        }

        List<Integer> recipeIds;
        try {
            recipeIds = parseRecipeIds(selectedIdsParam);
        } catch (IllegalArgumentException e) {
            setFlash(req, FLASH_ERROR, e.getMessage());
            resp.sendRedirect(redirectUrl);
            return;
        }

        String action = rawAction.trim().toUpperCase(Locale.ROOT);
        switch (action) {
            case "PUBLISH" -> handlePublish(req, recipeIds);
            case "REJECT" -> handleReject(req, recipeIds, req.getParameter("reason"));
            default -> setFlash(req, FLASH_ERROR, "Action de modération non reconnue : " + action);
        }

        // PRG : retour systématique en page 1 de "À valider" (les recettes traitées ont quitté la liste)
        resp.sendRedirect(redirectUrl);
    }

    private void handlePublish(HttpServletRequest req, List<Integer> recipeIds) {
        try {
            boolean success = recipeDao.validateRecipes(recipeIds);
            if (success) {
                String msg = (recipeIds.size() == 1)
                        ? "La recette a été publiée avec succès."
                        : recipeIds.size() + " recettes ont été publiées avec succès.";
                setFlash(req, FLASH_SUCCESS, msg);
            } else {
                setFlash(req, FLASH_ERROR, "Une erreur est survenue lors de la publication des recettes.");
            }
        } catch (Exception e) {
            setFlash(req, FLASH_ERROR, "Erreur lors de la publication : " + e.getMessage());
        }
    }

    private void handleReject(HttpServletRequest req, List<Integer> recipeIds, String rawReason) {
        String reason = (rawReason != null) ? rawReason.trim() : "";
        if (reason.isEmpty()) {
            setFlash(req, FLASH_ERROR, "Un motif est obligatoire pour rejeter une sélection de recettes.");
            return;
        }

        // À décommenter dès que rejectRecipes(recipeIds, reason) est ajouté dans RecipeDao et l'API :
        // try {
        //     boolean success = recipeDao.rejectRecipes(recipeIds, reason);
        //     if (success) {
        //         String msg = (recipeIds.size() == 1)
        //                 ? "La recette a été refusée."
        //                 : recipeIds.size() + " recettes ont été refusées.";
        //         setFlash(req, FLASH_SUCCESS, msg);
        //     } else {
        //         setFlash(req, FLASH_ERROR, "Une erreur est survenue lors du refus des recettes.");
        //     }
        // } catch (Exception e) {
        //     setFlash(req, FLASH_ERROR, "Erreur lors du refus : " + e.getMessage());
        // }
        setFlash(req, FLASH_ERROR, "Le rejet par lot n'est pas encore branché côté API/DAO (motif reçu : \"" + reason + "\").");
    }

    private void popFlashMessages(HttpSession session, HttpServletRequest req) {
        if (session == null) {
            return;
        }
        Object success = session.getAttribute(FLASH_SUCCESS);
        if (success != null) {
            req.setAttribute("successMessage", success.toString());
            session.removeAttribute(FLASH_SUCCESS);
        }
        Object error = session.getAttribute(FLASH_ERROR);
        if (error != null) {
            req.setAttribute("error", error.toString());
            session.removeAttribute(FLASH_ERROR);
        }
    }

    private void setFlash(HttpServletRequest req, String key, String message) {
        req.getSession(true).setAttribute(key, message);
    }

    private void appendError(HttpServletRequest req, String newMessage) {
        String existing = (String) req.getAttribute("error");
        req.setAttribute("error", (existing == null || existing.isBlank())
                ? newMessage
                : existing + " | " + newMessage);
    }

    private int parsePage(String value) {
        if (value == null || value.isBlank()) return 1;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Numéro de page invalide");
        }
    }

    private List<Integer> parseRecipeIds(String[] raw) {
        List<Integer> result = new ArrayList<>();
        for (String s : raw) {
            if (s == null || s.isBlank()) {
                continue;
            }
            try {
                int id = Integer.parseInt(s.trim());
                if (!result.contains(id)) {
                    result.add(id);
                }
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Identifiant de recette invalide.");
            }
        }
        if (result.isEmpty()) {
            throw new IllegalArgumentException("Veuillez sélectionner au moins une recette valide.");
        }
        return result;
    }
}