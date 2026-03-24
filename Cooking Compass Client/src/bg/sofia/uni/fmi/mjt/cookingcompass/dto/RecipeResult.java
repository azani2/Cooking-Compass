package bg.sofia.uni.fmi.mjt.cookingcompass.dto;

import bg.sofia.uni.fmi.mjt.cookingcompass.api.labels.DietLabel;
import bg.sofia.uni.fmi.mjt.cookingcompass.api.labels.HealthLabel;
import bg.sofia.uni.fmi.mjt.cookingcompass.api.labels.MealType;

import java.util.Collections;
import java.util.List;

public record RecipeResult(String label,
                           List<DietLabel> dietLabels,
                           List<HealthLabel> healthLabels,
                           Double totalWeight,
                           List<String> cuisineTypes,
                           List<MealType> mealTypes,
                           List<String> dishTypes,
                           String ingredientLines,
                           double calories) {
    private static List<String> generateList(String[] strings) {
        if (strings == null || strings.length == 0) {
            return Collections.emptyList();
        }
        return List.of(strings);
    }

    public static RecipeResult of(Recipe rawRecipe) {
        List<DietLabel> diet = DietLabel.toDietLabels(rawRecipe.dietLabels());
        List<HealthLabel> health = HealthLabel.toHealthLabels(rawRecipe.healthLabels());
        List<MealType> mealType = MealType.toMealTypes(rawRecipe.mealType());

        String ingredientLines;
        if (rawRecipe.ingredientLines() != null) {
            ingredientLines = String.join(", ", rawRecipe.ingredientLines());
        } else {
            ingredientLines = "";
        }

        return new RecipeResult(rawRecipe.label(), diet, health, rawRecipe.totalWeight(),
            rawRecipe.cuisineType(), mealType, rawRecipe.dishType(), ingredientLines, rawRecipe.calories());
    }

    @Override
    public String toString() {
        String parsedDishTypes = "";
        if (dishTypes != null && !dishTypes().isEmpty()) {
            parsedDishTypes = "\tDish type: " + String.join(", ", dishTypes) + System.lineSeparator();
        }
        String parsedCalories = "";
        if (calories != 0) {
            parsedCalories = "\tCalories: " + calories + System.lineSeparator();
        }

        return "Recipe label: " +
                label + System.lineSeparator() +
                "\tDiet labels: " +
                String.join(", ", DietLabel.dietLabelsNames(dietLabels)) + System.lineSeparator() +
                "\tHealth labels: " +
                String.join(", ", HealthLabel.healthLabelsNames(healthLabels)) + System.lineSeparator() +
                "\tTotal weight: " +
                totalWeight + System.lineSeparator() +
                "\tCuisine type: " +
                String.join(", ", cuisineTypes) + System.lineSeparator() +
                parsedDishTypes + parsedCalories +
                "\tIngredient lines: " +
                ingredientLines();
    }
}
