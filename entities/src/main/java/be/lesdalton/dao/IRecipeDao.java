package be.lesdalton.dao;

import be.lesdalton.enums.ScopeEnum;
import be.lesdalton.exception.BackendException;
import be.lesdalton.models.Recipe;
import be.lesdalton.models.RecipePage;
import be.lesdalton.models.RecipeSearchCriteria;

import java.io.IOException;
import java.sql.SQLException;

public interface IRecipeDao extends Dao<Integer, Recipe> {
    RecipePage findRecipes(RecipeSearchCriteria criteria, ScopeEnum scope, String identity) throws IOException, InterruptedException, SQLException, BackendException;
}