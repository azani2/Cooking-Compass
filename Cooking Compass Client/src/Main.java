import bg.sofia.uni.fmi.mjt.cookingcompass.CookingCompassClient;
import bg.sofia.uni.fmi.mjt.cookingcompass.api.CookingCompassHttpClient;
import bg.sofia.uni.fmi.mjt.cookingcompass.api.CookingCompassQueryParam;
import bg.sofia.uni.fmi.mjt.cookingcompass.api.CookingCompassRequest;
import bg.sofia.uni.fmi.mjt.cookingcompass.api.RecipesResult;
import bg.sofia.uni.fmi.mjt.cookingcompass.api.labels.MealType;
import bg.sofia.uni.fmi.mjt.cookingcompass.dto.RecipeResult;
import bg.sofia.uni.fmi.mjt.cookingcompass.exception.CookingCompassClientException;

import java.net.http.HttpClient;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main {
    public static void printResult(List<RecipesResult> result) {
        int pageNumber = 1;
        int recipeNumber = 1;
        for (RecipesResult page : result) {
            System.out.println(System.lineSeparator() + "Page # " + pageNumber + System.lineSeparator());

            for (RecipeResult recipe : page.recipeResults()) {
                System.out.println("Recipe # " + recipeNumber + " : ");
                recipeNumber++;
                System.out.println(recipe.toString());
            }
            pageNumber++;
        }
    }

    public static void main(String[] args) throws CookingCompassClientException {
        CookingCompassHttpClient httpClient = new CookingCompassHttpClient(HttpClient.newHttpClient());
        Map<String, List<RecipesResult>> results = new HashMap<>();
        CookingCompassClient client = new CookingCompassClient(httpClient, results);

        List<RecipesResult> firstResult =
                client.execute(CookingCompassRequest.newRequest("broccoli cheese sugar").build());
        printResult(firstResult);

        List<RecipesResult> secondResult =
                client.execute(CookingCompassRequest.newRequest("broccoli cheese milk")
                        .forMealTypes(List.of(MealType.TEATIME))
                        .getWithParams(List.of(CookingCompassQueryParam.CALORIES))
                        .build());
        printResult(secondResult);

    }
}