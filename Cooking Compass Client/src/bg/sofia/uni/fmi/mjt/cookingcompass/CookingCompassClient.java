package bg.sofia.uni.fmi.mjt.cookingcompass;

import bg.sofia.uni.fmi.mjt.cookingcompass.api.CookingCompassHttpClient;
import bg.sofia.uni.fmi.mjt.cookingcompass.api.CookingCompassRequest;
import bg.sofia.uni.fmi.mjt.cookingcompass.api.RecipesResult;
import bg.sofia.uni.fmi.mjt.cookingcompass.exception.CookingCompassClientException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CookingCompassClient {
    private static final int SAVED_RESULTS_LIMIT = 10;
    private Map<String, List<RecipesResult>> savedResults;
    private final CookingCompassHttpClient client;

    public CookingCompassClient(CookingCompassHttpClient client,
                                Map<String, List<RecipesResult>> savedResults) {
        this.client = client;
        this.savedResults = savedResults;
    }

    void updateSaved(CookingCompassRequest request, List<RecipesResult> results) {
        if (savedResults.size() >= SAVED_RESULTS_LIMIT) {
            savedResults = new HashMap<>();
        }
        savedResults.put(request.uri().toString(), results);
    }

    public List<RecipesResult> execute(CookingCompassRequest request) throws CookingCompassClientException {
        if (savedResults.containsKey(request.uri().toString())) {
            return savedResults.get(request.uri().toString());
        }

        List<RecipesResult> result = client.getPages(request.uri());
        updateSaved(request, result);
        return result;
    }
}
