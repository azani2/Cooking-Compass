package bg.sofia.uni.fmi.mjt.cookingcompass.api.labels;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

public enum MealType {
    DEFAULT(""),
    BREAKFAST("breakfast"),
    BRUNCH("brunch"),
    LUNCH_DINNER("lunch/dinner"),
    SNACK("snack"),
    TEATIME("teatime");

    final String name;

    MealType(String name) {
        this.name = name;
    }

    public String mealType() {
        return name;
    }

    public static MealType of(String keyword) {
        return switch (keyword.toLowerCase()) {
            case "breakfast" -> MealType.BREAKFAST;
            case "brunch" -> MealType.BRUNCH;
            case "lunch", "dinner", "lunch/dinner" -> MealType.LUNCH_DINNER;
            case "snack" -> MealType.SNACK;
            case "teatime" -> MealType.TEATIME;
            default-> MealType.DEFAULT;
        };
    }

    public static List<String> mealTypesNames(List<MealType> toParse) {
        if (toParse == null) {
            throw new IllegalArgumentException("List of enums was null.");
        }
        return toParse.stream().map(MealType::mealType).toList();
    }

    public static List<MealType> toMealTypes(Collection<String> toParse) {
        if (toParse == null) {
            return Collections.emptyList();
        }
        return toParse.stream()
            .map(s -> MealType.of(s.toLowerCase()))
            .toList();
    }
}
