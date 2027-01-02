package be.lesdalton.dao;

import be.lesdalton.enums.ScopeEnum;
import be.lesdalton.exception.BackendException;
import be.lesdalton.models.Recipe;
import be.lesdalton.models.RecipePage;
import be.lesdalton.models.RecipeSearchCriteria;
import be.lesdalton.models.User;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

public interface IRecipeDao extends Dao<Integer, Recipe> {
    Optional<Integer> incrementViews(int recipeId) throws BackendException;
    RecipePage findRecipes(RecipeSearchCriteria criteria, ScopeEnum scope, String identity) throws IOException, InterruptedException, SQLException, BackendException;
    default boolean update (Recipe recipe, User auth_user) throws BackendException{
        return false;
    }
}