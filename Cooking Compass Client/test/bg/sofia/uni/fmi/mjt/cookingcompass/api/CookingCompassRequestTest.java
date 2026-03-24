package bg.sofia.uni.fmi.mjt.cookingcompass.api;

import bg.sofia.uni.fmi.mjt.cookingcompass.api.labels.HealthLabel;
import bg.sofia.uni.fmi.mjt.cookingcompass.api.labels.MealType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CookingCompassRequestTest {
    private static final String REQUESTS_BEGIN = "https://api.edamam.com/api/recipes/" +
            "v2?type=public&app_id=734554bf&app_key=520083d314bf536b232c35340aea0b96&";
    private static final String REQUESTS_END = "field=label&field=dietLabels&field=healthLabels&" +
            "field=totalWeight&field=cuisineType&field=mealType&field=dishType&field=ingredientLines";

    @Test
    void testGenerateURIOk() {
        var request = CookingCompassRequest.newRequest("keyword1")
            .withKeywords("keyword")
            .build();

        assertEquals(
            REQUESTS_BEGIN +
                "q=keyword1,%20keyword&" +
                REQUESTS_END,
            request.uri().toString(),
            "Expected uri does not match result.");
    }

    @Test
    void testGenerateURIWithMealTypeOk() {
        var request = CookingCompassRequest.newRequest("keyword1")
                .forMealTypes(List.of(MealType.LUNCH_DINNER))
                .withKeywords("keyword")
                .build();

        assertEquals(
                REQUESTS_BEGIN +
                        "q=keyword1,%20keyword&mealType=lunch/dinner&" +
                        REQUESTS_END,
                request.uri().toString(),
                "Expected uri does not match result.");
    }

    @Test
    void testGenerateURIWithMealTypeAndHealthLabelsOk() {
        var request = CookingCompassRequest.newRequest("keyword1")
                .forMealTypes(List.of(MealType.LUNCH_DINNER))
                .hasHealthLabels(List.of(HealthLabel.ALCOHOL_FREE))
                .withKeywords("keyword")
                .build();

        assertEquals(
                REQUESTS_BEGIN +
                        "q=keyword1,%20keyword&mealType=lunch/dinner&health=alcohol-free&" +
                        REQUESTS_END,
                request.uri().toString(),
                "Expected uri does not match result.");
    }

}
