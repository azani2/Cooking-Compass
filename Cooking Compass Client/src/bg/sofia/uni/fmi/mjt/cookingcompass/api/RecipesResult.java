package bg.sofia.uni.fmi.mjt.cookingcompass.api;

import bg.sofia.uni.fmi.mjt.cookingcompass.dto.RecipeResult;

import java.util.List;

public record RecipesResult(List<RecipeResult> recipeResults) {
    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        for (RecipeResult r : recipeResults) {
            builder.append(r.toString());
            builder.append(System.lineSeparator());
        }
        return builder.toString();
    }

}
