package bg.sofia.uni.fmi.mjt.cookingcompass.api;

import java.util.List;

public enum CookingCompassQueryParam {
    LABEL("label"),
    DIET_LABELS("dietLabels"),
    HEALTH_LABELS("healthLabels"),
    TOTAL_WEIGHT("totalWeight"),
    CUISINE_TYPE("cuisineType"),
    MEAL_TYPE("mealType"),
    DISH_TYPE("dishType"),
    INGREDIENT_LINES("ingredientLines"),
    CALORIES("calories");

    final String name;

    CookingCompassQueryParam(String name) {
        this.name = name;
    }

    public String param() {
        return name;
    }

    public static List<String> paramsNames(List<CookingCompassQueryParam> toParse) {
        return toParse.stream().map(CookingCompassQueryParam::param).toList();
    }
}
