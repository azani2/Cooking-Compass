package bg.sofia.uni.fmi.mjt.cookingcompass;

import bg.sofia.uni.fmi.mjt.cookingcompass.api.CookingCompassHttpClient;
import bg.sofia.uni.fmi.mjt.cookingcompass.api.CookingCompassRequest;
import bg.sofia.uni.fmi.mjt.cookingcompass.api.RecipesResult;
import bg.sofia.uni.fmi.mjt.cookingcompass.dto.RecipeResult;
import bg.sofia.uni.fmi.mjt.cookingcompass.exception.CookingCompassClientException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.any;

@ExtendWith(MockitoExtension.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CookingCompassClientTest {
    private List<RecipesResult> recipes;

    @Mock
    private CookingCompassRequest request;
    private URI requestURI;

    @Mock
    private CookingCompassHttpClient cookingCompassHttpClient;
    @Mock
    private Map<String, List<RecipesResult>> savedResults;
    private CookingCompassClient client;

    @BeforeEach
    void setup() throws URISyntaxException {
        client = new CookingCompassClient(cookingCompassHttpClient, savedResults);
        recipes = new ArrayList<>();
        recipes.add(new RecipesResult(List.of(new RecipeResult("test",
                Collections.emptyList(),
                Collections.emptyList(),
                0.0,
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList(),
                "",
                0))));

        requestURI = new URI("https://api.edamam.com/api/recipes/v2?type=public&" +
                "app_id=734554bf&app_key=520083d314bf536b232c35340aea0b96&q=test&field" +
                "=label&field=dietLabels&field=healthLabels&field=totalWeight&field=" +
                "cuisineType&field=mealType&field=dishType&field=ingredientLines");
        when(request.uri()).thenReturn(requestURI);
    }

    @Test
    void testExecuteWithSavedResult() throws CookingCompassClientException {
        when(savedResults.containsKey(requestURI.toString())).thenReturn(true);
        when(savedResults.get(any())).thenReturn(recipes);
        List<RecipesResult> result = client.execute(request);

        assertEquals(recipes.size(), result.size(),
                "Expected collection size (pages number) { 1 } does not match actual: { " +
                        result.size() + " }.");
        assertEquals(recipes.getFirst().recipeResults().getFirst().label(),
                result.getFirst().recipeResults().getFirst().label(),
                "Expected received recipe label { " + recipes.getFirst().recipeResults().getFirst().label() +
                        " } does not match actual: { " + result.getFirst().recipeResults().getFirst().label() + " }.");
    }

    @Test
    void testExecuteSuccess() throws CookingCompassClientException {
        when(cookingCompassHttpClient.getPages(any())).thenReturn(recipes);
        when(savedResults.containsKey(requestURI.toString())).thenReturn(false);

        List<RecipesResult> result = client.execute(request);

        assertEquals(recipes.size(), result.size(),
                "Expected collection size { 1 } does not match actual: { " + result.size() + " }.");
        assertEquals(recipes.getFirst().recipeResults().getFirst().label(),
                result.getFirst().recipeResults().getFirst().label(),
                "Expected received recipe label { " + recipes.getFirst().recipeResults().getFirst().label() +
                        " } does not match actual: { " + result.getFirst().recipeResults().getFirst().label() + " }.");
    }

    @Test
    void testExecuteWithLimitReached() throws CookingCompassClientException {
        when(cookingCompassHttpClient.getPages(any())).thenThrow(CookingCompassClientException.class);

        assertThrows(CookingCompassClientException.class, () -> client.execute(request),
                "CookingCompassClientException was expected with code 429 - \"Too many requests\" " +
                        "was expected, but was not thrown.");

    }

    void sendManyRequests() throws CookingCompassClientException {
        for (int i = 1; i <= 12; i++) {
            client.execute(request);
        }
    }

    @Test
    void testExecuteLimitReachedButRequestsAreCached() throws CookingCompassClientException {
        when(savedResults.containsKey(request.uri().toString())).thenReturn(true);
        when(savedResults.get(request.uri().toString())).thenReturn(recipes);

        assertDoesNotThrow(this::sendManyRequests, "No exception was expected to be thrown, but was thrown.");

    }
}
