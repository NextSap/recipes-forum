package be.lesdalton.dao;

import be.lesdalton.exception.BackendException;
import be.lesdalton.models.Recipe;
import be.lesdalton.models.RecipePage;
import be.lesdalton.search.RecipeSearchCriteria;

import java.io.IOException;
import java.sql.SQLException;

public interface IRecipeDao extends Dao<Integer, Recipe> {
    RecipePage findRecipes(RecipeSearchCriteria criteria, String authContext) throws IOException, InterruptedException, SQLException, BackendException;
}